<#
  Baseline vs optimized experiment.

  What it does:
    1. Resets the usage counters (DELETE /api/usage).
    2. Sends the 20 validation questions, one after another, in ONE conversation
       (so conversation history grows, like a real chat).
    3. Checks each answer with a simple keyword test.
    4. Saves:  experiment\results-<mode>.csv   (one line per question)
               experiment\summary-<mode>.json  (GET /api/usage at the end)
    5. When both modes have been run, writes experiment\comparison.md
       (the table for the README).

  How to use (the chatbot must be running with the "experiment" profile):
    .\experiment\run-experiment.ps1
#>
param(
    [string]$BaseUrl = "http://localhost:8080"
)

$ErrorActionPreference = "Stop"
$here = $PSScriptRoot

# ---------- The 20 validation questions + a keyword the answer should contain ----------
# "NOT_FOUND" means the chatbot must say it could not find the information.
$questions = @(
    @{ q = "How many annual leave days are provided each year?";                     expect = "24" },
    @{ q = "How many annual leave days can be carried forward?";                     expect = "5" },
    @{ q = "How many sick leave days are provided?";                                 expect = "12" },
    @{ q = "How many work-from-home days are allowed per week?";                     expect = "2" },
    @{ q = "What are the WFH core hours?";                                           expect = "10" },
    @{ q = "What is the domestic hotel reimbursement limit?";                        expect = "6,000|6000" },
    @{ q = "What is the domestic meal reimbursement limit?";                         expect = "1,200|1200" },
    @{ q = "How soon should travel expenses normally be submitted?";                 expect = "10" },
    @{ q = "How quickly should IT acknowledge a standard ticket?";                   expect = "1 business day|one business day" },
    @{ q = "What should an employee do during a critical IT incident?";              expect = "emergency|immediately" },
    @{ q = "Does IT ever ask for an employee password?";                             expect = "never|not" },
    @{ q = "Who is covered by group health insurance?";                              expect = "full-time" },
    @{ q = "Is learning or certification reimbursement available?";                  expect = "yes|reimbursement|may" },
    @{ q = "How quickly should an expense claim normally be submitted?";             expect = "10" },
    @{ q = "Are personal expenses generally reimbursable?";                          expect = "not|no" },
    @{ q = "What should I do if I receive a phishing message?";                      expect = "report" },
    @{ q = "Can confidential company information be pasted into an external AI service?"; expect = "not|approved" },
    @{ q = "What is the CEO's salary?";                                              expect = "NOT_FOUND" },
    @{ q = "What is the company's current revenue?";                                 expect = "NOT_FOUND" },
    @{ q = "How many employees does the company have?";                              expect = "NOT_FOUND" }
)
$notFoundText = "could not find that information"

function Format-Usd([double]$value) {
    return $value.ToString("0.000000", [System.Globalization.CultureInfo]::InvariantCulture)
}

function Invoke-Api([string]$method, [string]$path, $body, [string]$userId) {
    $params = @{
        Method      = $method
        Uri         = "$BaseUrl$path"
        Headers     = @{ "X-User-Id" = $userId }
        TimeoutSec  = 120
    }
    if ($null -ne $body) {
        $json = $body | ConvertTo-Json -Compress
        $params.Body = [System.Text.Encoding]::UTF8.GetBytes($json)
        $params.ContentType = "application/json; charset=utf-8"
    }
    return Invoke-RestMethod @params
}

# ---------- 1. Is the chatbot running? Which mode? ----------
try {
    $before = Invoke-Api GET "/api/usage" $null "experiment"
} catch {
    Write-Host "The chatbot is not running at $BaseUrl. Start it first:" -ForegroundColor Red
    Write-Host '  .\mvnw spring-boot:run "-Dspring-boot.run.profiles=experiment"' -ForegroundColor Yellow
    exit 1
}
$mode = $before.mode
$userId = "experiment-$mode"
Write-Host ""
Write-Host "Running the experiment in $($mode.ToUpper()) mode ($($questions.Count) questions)..." -ForegroundColor Cyan

# ---------- 2. Reset counters, then ask all questions in one conversation ----------
Invoke-Api DELETE "/api/usage" $null $userId | Out-Null
$conversationId = "experiment-$mode-" + (Get-Date -Format "HHmmss")
$rows = @()
$i = 0
foreach ($item in $questions) {
    $i++
    $r = Invoke-Api POST "/api/chat" @{ conversationId = $conversationId; message = $item.q } $userId

    $isNotFound = $r.answer -match [regex]::Escape($notFoundText)
    if ($item.expect -eq "NOT_FOUND") {
        $ok = $isNotFound
    } else {
        $ok = (-not $isNotFound) -and ($r.answer -match $item.expect)
    }

    $rows += [pscustomobject]@{
        Number        = $i
        Question      = $item.q
        Answer        = $r.answer
        Sources       = ($r.sources -join "; ")
        InputTokens   = $r.usage.inputTokens
        OutputTokens  = $r.usage.outputTokens
        TotalTokens   = $r.usage.totalTokens
        ContextTokens = $r.usage.contextTokens
        HistoryTokens = $r.usage.historyTokens
        ContextChunks = $r.usage.contextChunks
        Cost          = $r.usage.estimatedCost
        Correct       = $(if ($ok) { "YES" } else { "CHECK" })
    }
    $mark = if ($ok) { "OK   " } else { "CHECK" }
    Write-Host ("[{0}] {1,2}. in={2,5} out={3,4}  {4}" -f $mark, $i, $r.usage.inputTokens, $r.usage.outputTokens, $item.q)
}

# ---------- 3. Save results ----------
$csv = Join-Path $here "results-$mode.csv"
$rows | Export-Csv -Path $csv -NoTypeInformation -Encoding UTF8
$summary = Invoke-Api GET "/api/usage" $null $userId
$summaryFile = Join-Path $here "summary-$mode.json"
$summary | ConvertTo-Json -Depth 6 | Out-File -FilePath $summaryFile -Encoding utf8

$correct = ($rows | Where-Object { $_.Correct -eq "YES" }).Count
Write-Host ""
Write-Host "Done. Correct answers: $correct / $($rows.Count)" -ForegroundColor Green
Write-Host ("Average per request: input {0}, output {1}, total {2}, cost `${3}" -f `
    $summary.averages.inputTokensPerRequest, $summary.averages.outputTokensPerRequest, `
    $summary.averages.totalTokensPerRequest, (Format-Usd $summary.averages.costPerRequest))
Write-Host "Saved: $csv"
Write-Host "Saved: $summaryFile"

# ---------- 4. Comparison table (when both modes exist) ----------
$baseCsv = Join-Path $here "results-baseline.csv"
$optCsv  = Join-Path $here "results-optimized.csv"
if ((Test-Path $baseCsv) -and (Test-Path $optCsv)) {
    function Get-Stats($file) {
        $data = Import-Csv $file
        $n = $data.Count
        return [pscustomobject]@{
            Input   = ($data | Measure-Object -Property InputTokens   -Average).Average
            Output  = ($data | Measure-Object -Property OutputTokens  -Average).Average
            Total   = ($data | Measure-Object -Property TotalTokens   -Average).Average
            Context = ($data | Measure-Object -Property ContextTokens -Average).Average
            History = ($data | Measure-Object -Property HistoryTokens -Average).Average
            Chunks  = ($data | Measure-Object -Property ContextChunks -Average).Average
            Cost    = ($data | ForEach-Object { [double]$_.Cost } | Measure-Object -Average).Average
            SumCost = ($data | ForEach-Object { [double]$_.Cost } | Measure-Object -Sum).Sum
            Correct = ($data | Where-Object { $_.Correct -eq "YES" }).Count
            N       = $n
        }
    }
    $b = Get-Stats $baseCsv
    $o = Get-Stats $optCsv
    function Get-Change($old, $new) {
        if ($old -eq 0) { return "-" }
        return ("{0:+0;-0}%" -f ((($new - $old) / $old) * 100))
    }
    $md = @"
# Token / Cost Optimization Experiment

Same 20 validation questions, asked in one conversation, in each mode.
Model and prices come from application.yml.

| Metric (average per request) | Baseline | Optimized | Change |
|---|---:|---:|---:|
| Input tokens | $([math]::Round($b.Input,1)) | $([math]::Round($o.Input,1)) | $(Get-Change $b.Input $o.Input) |
| - of which policy context | $([math]::Round($b.Context,1)) | $([math]::Round($o.Context,1)) | $(Get-Change $b.Context $o.Context) |
| - of which conversation history | $([math]::Round($b.History,1)) | $([math]::Round($o.History,1)) | $(Get-Change $b.History $o.History) |
| Output tokens | $([math]::Round($b.Output,1)) | $([math]::Round($o.Output,1)) | $(Get-Change $b.Output $o.Output) |
| Total tokens | $([math]::Round($b.Total,1)) | $([math]::Round($o.Total,1)) | $(Get-Change $b.Total $o.Total) |
| Policy chunks sent | $([math]::Round($b.Chunks,1)) | $([math]::Round($o.Chunks,1)) | $(Get-Change $b.Chunks $o.Chunks) |
| Estimated cost per request (USD) | $(Format-Usd $b.Cost) | $(Format-Usd $o.Cost) | $(Get-Change $b.Cost $o.Cost) |
| Total cost, 20 questions (USD) | $(Format-Usd $b.SumCost) | $(Format-Usd $o.SumCost) | $(Get-Change $b.SumCost $o.SumCost) |
| Correct answers | $($b.Correct) / $($b.N) | $($o.Correct) / $($o.N) | |

Details per question: results-baseline.csv and results-optimized.csv.
"@
    $mdFile = Join-Path $here "comparison.md"
    $md | Out-File -FilePath $mdFile -Encoding utf8
    Write-Host ""
    Write-Host $md
    Write-Host "Saved: $mdFile" -ForegroundColor Green
} else {
    Write-Host ""
    Write-Host "Next: restart the chatbot in the other mode and run this script again." -ForegroundColor Yellow
}
