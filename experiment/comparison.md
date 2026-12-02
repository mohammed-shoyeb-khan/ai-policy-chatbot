# Token / Cost Optimization Experiment

Same 20 validation questions, asked in one conversation, in each mode.
Model and prices come from application.yml.

| Metric (average per request) | Baseline | Optimized | Change |
|---|---:|---:|---:|
| Input tokens | 893 | 430.6 | -52% |
| - of which policy context | 438.7 | 120.8 | -72% |
| - of which conversation history | 340.3 | 201.4 | -41% |
| Output tokens | 17.9 | 17.7 | -1% |
| Total tokens | 910.8 | 448.4 | -51% |
| Policy chunks sent | 15 | 4.1 | -73% |
| Estimated cost per request (USD) | 0.000145 | 0.000076 | -48% |
| Total cost, 20 questions (USD) | 0.002898 | 0.001511 | -48% |
| Correct answers | 20 / 20 | 20 / 20 | |

Details per question: results-baseline.csv and results-optimized.csv.
