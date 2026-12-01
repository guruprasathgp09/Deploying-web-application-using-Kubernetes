# ORACULUM — Intelligent Astral Guessing Engine Architecture

## 1. Product Identity & Vision

**ORACULUM** (*"The Astral Mind-Reader"*) is an original, production-grade AI character, entity, and object guessing platform. Guided by **Zephyr the Astral Oracle**, players think of any fictional character, movie icon, anime hero, superhero, celebrity, historical figure, animal, vehicle, or everyday object, and Oraculum progressively narrows down the hypothesis space using real-time **Bayesian probability updating** and **Shannon Information Gain** question selection.

---

## 2. System Architecture

```
+-------------------------------------------------------------------------+
|                        CLIENT TIER (React 18 + TS)                      |
|  - Landing & Live Telemetry     - Category Selector (+ Custom Category) |
|  - Interactive Question Engine  - Live Top-Candidate Probability Meter  |
|  - Reveal & Guess Screen        - Adaptive Learning & Submission Flow   |
|  - Protected Admin Dashboard    - CSV Bulk Import & Moderation Queue    |
+------------------------------------+------------------------------------+
                                     | HTTPS / REST JSON (JWT + Rate Limit)
                                     v
+-------------------------------------------------------------------------+
|                    APPLICATION TIER (Spring Boot 3 / Java 21)           |
|  - Security Filter Chain (JWT Auth, RBAC, Rate Limiting, CORS)          |
|  - GameController / CandidateController / CategoryController / AdminAPI |
|  - BayesianPredictionEngine (Prior, Likelihood, Posterior, Entropy, IG) |
|  - AdaptiveLearningService (Moderation Queue + Confidence Updating)     |
|  - CsvImportService (Bulk Candidate & Attribute Matrix Importer)        |
+------------------------------------+------------------------------------+
                                     | JPA / Hibernate + Flyway Migrations
                                     v
+-------------------------------------------------------------------------+
|                        DATA TIER (MySQL 8.0)                            |
|  11 Normalized Relational Tables:                                       |
|  users, categories, candidates, attributes, candidate_attributes,       |
|  questions, game_sessions, game_answers, guesses, user_feedback,        |
|  candidate_submissions                                                  |
+-------------------------------------------------------------------------+
```

---

## 3. Core Mathematical & AI Engine Design

### 3.1 Prior Probability Initialization
Each candidate $c \in \mathcal{C}$ has a popularity score $s_c \ge 1$ and historical guess frequency $g_c \ge 0$. The initial prior probability with Laplace smoothing ($\alpha = 10.0$) is:

$$P_0(c) = \frac{s_c + 0.5 \cdot g_c + \alpha}{\sum_{c' \in \mathcal{C}} (s_{c'} + 0.5 \cdot g_{c'} + \alpha)}$$

### 3.2 Weighted Answer Mapping
User responses map to continuous target confidence values $u \in [0, 1]$:
- `YES` $\rightarrow 1.00$
- `PROBABLY` $\rightarrow 0.75$
- `DONT_KNOW` $\rightarrow 0.50$
- `PROBABLY_NOT` $\rightarrow 0.25$
- `NO` $\rightarrow 0.00$

### 3.3 Smoothed Bayesian Likelihood Update
For candidate $c$ and attribute $a$:
- $v_{c,a} \in [0, 1]$ is the expected attribute value for candidate $c$ (defaults to $0.50$ if missing).
- $w_{c,a} \in [0, 1]$ is the attribute confidence for candidate $c$ (defaults to $0.00$ if missing).
- $\gamma_a \in [0.5, 3.0]$ is the global discriminative weight of attribute $a$.
- $\epsilon = 0.08$ is the Laplace floor preventing zero-probability elimination on noisy/inconsistent user answers.

When $u = 0.50$ (`DONT_KNOW`), the likelihood is near-neutral:
$$L(u = 0.50 \mid c, a) = 1.0 - 0.12 \cdot w_{c,a} \cdot |2 v_{c,a} - 1|$$

When $u \neq 0.50$, agreement is $m_{c,a}(u) = 1 - |u - v_{c,a}|$, blended by attribute confidence $w_{c,a}$:
$$L(u \mid c, a) = \left[ (1 - w_{c,a}) \cdot 0.50 + w_{c,a} \cdot \left( \epsilon + (1 - 2\epsilon) \cdot m_{c,a}(u) \right) \right]^{\gamma_a}$$

Posterior update after answer $(a, u)$:
$$P_{t+1}(c) = \frac{P_t(c) \cdot L(u \mid c, a)}{\sum_{c' \in \mathcal{C}} P_t(c') \cdot L(u \mid c', a)}$$

### 3.4 Shannon Entropy & Information Gain Question Selection
Current distribution entropy:
$$H(\mathcal{C}) = -\sum_{c \in \mathcal{C}} P(c) \log_2 P(c)$$

For every unanswered question $q$ linked to attribute $a$, we evaluate possible user responses $y \in \{\text{YES}, \text{PROBABLY}, \text{DONT\_KNOW}, \text{PROBABLY\_NOT}, \text{NO}\}$:
1. Marginal probability of user answering $y$:
   $$P(y \mid a) = \sum_{c \in \mathcal{C}} P(c) \cdot P(y \mid c, a)$$
2. Conditional posterior entropy if user answers $y$:
   $$H(\mathcal{C} \mid a = y) = -\sum_{c \in \mathcal{C}} P(c \mid a = y) \log_2 P(c \mid a = y)$$
3. Expected Information Gain:
   $$IG(q) = H(\mathcal{C}) - \sum_{y} P(y \mid a) H(\mathcal{C} \mid a = y)$$

The engine selects $\arg\max_{q \notin \text{Asked}} IG(q) \cdot \text{coverage}(a) \cdot \text{priority}(q)$.

### 3.5 Multi-Tier Guess Threshold & Coverage Policy
- **Strong Threshold ($\ge 90\%$):** Immediately triggers a guess once minimum coverage ($\ge 4$ questions asked, or $\ge 3$ questions with $\ge 96\%$ posterior) is met.
- **Consider Threshold ($70\% - 89\%$):** Triggers a guess when $\ge 6$ questions have been asked and the lead candidate has at least a $2.5\times$ ratio over the runner-up, or when $\ge 12$ questions have been asked.
- **Continue Asking ($< 70\%$):** Continues selecting maximum-IG questions up to the session limit (20 questions), or triggers a **Fallback Discovery Flow** if all high-gain questions are exhausted.

---

## 4. Relational Database Schema (11 Tables)

1. `users` — Admin and player accounts with BCrypt password hashes and RBAC roles (`ROLE_ADMIN`, `ROLE_USER`).
2. `categories` — Domains (`movies`, `anime`, `superheroes`, `celebrities`, `animals`, `historical-figures`, `vehicles`, `objects`, `fictional-characters`, plus custom categories).
3. `candidates` — Guessable entities with metadata, popularity score, verified flag, and accuracy telemetry.
4. `attributes` — Canonical semantic traits (`is_fictional`, `is_superhero`, `from_marvel`, `is_animal`, etc.) with discriminative weights.
5. `candidate_attributes` — Normalized matrix linking `(candidate_id, attribute_id)` with `attribute_value` ($0.0 - 1.0$), `confidence` ($0.0 - 1.0$), and `sample_count`.
6. `questions` — Natural-language questions mapped to attributes and optional category scoping.
7. `game_sessions` — Concurrent session state tracking category filter, question count, rejected candidate IDs, top prediction, and session expiration.
8. `game_answers` — Ordered log of every question and weighted answer in a session (`UNIQUE(session_id, attribute_id)` prevents repeated questions).
9. `guesses` — Record of every guess made during a session, its confidence, step number, and outcome.
10. `user_feedback` — Player feedback and attribute corrections submitted after a session, gated by moderation status.
11. `candidate_submissions` — New candidate proposals from players with JSON attribute vectors, queued for Admin approval before entering global verified training data.
