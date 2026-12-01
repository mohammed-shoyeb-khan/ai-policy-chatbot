# Token / Cost Optimization Experiment

Same 20 validation questions, asked in one conversation, in each mode.
Model and prices come from application.yml.

| Metric (average per request) | Baseline | Optimized | Change |
|---|---:|---:|---:|
| Input tokens | 862.4 | 399.6 | -54% |
| - of which policy context | 438.7 | 120.8 | -72% |
| - of which conversation history | 340.8 | 199.9 | -41% |
| Output tokens | 18 | 17.4 | -3% |
| Total tokens | 880.5 | 417.1 | -53% |
| Policy chunks sent | 15 | 4.1 | -73% |
| Estimated cost per request (USD) | 0.000141 | 0.000071 | -50% |
| Total cost, 20 questions (USD) | 0.002810 | 0.001412 | -50% |
| Correct answers | 20 / 20 | 20 / 20 | |

Details per question: results-baseline.csv and results-optimized.csv.
