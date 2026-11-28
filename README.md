# WarmteWerk Gent — heat-pump quote demo

Small local demo for discovery interviews with heat-pump and insulation installers around Ghent. A fictional company site takes a quote request in Dutch or French. An assistant drafts a reply for the customer and a summary card for the installer. Nothing is emailed, and nothing is deployed.

WarmteWerk Gent is not a real company. The sample leads (Nora Niemand, Camille Fictif, Piet Proef) are invented. `@example.test` addresses and `0400 00 00 0x` numbers are not real people.

## What the screens show

1. **Home and quote form** (`/`, `/offerte`). Language switch NL/FR. Fields: name, email, optional phone, postcode, municipality, free-text message, language of the reply.
2. **Customer reply** (`/offerte/{id}`). A polite reply in the customer's language, asking only for what is still missing: house type, living surface, build year, current heating, budget, photos of the current installation and of the house.
3. **Installer board** (`/dashboard`, `/dashboard/{id}`). Facts, missing info, a seriousness score from 0 to 100 with the label serious or curious (shown as *ernstig* / *oriënterend* or *sérieux* / *curieux*), and a one-line reason.
4. **Premium note**, explicitly indicative and non-binding, pointing at [Mijn VerbouwPremie](https://www.vlaanderen.be/mijn-verbouwpremie). The demo does not state euro amounts as fact.
5. **Simulate no reply**. One button drafts a follow-up in the customer's language and proposes the next free weekday slot from a fake diary (Mon–Fri, 09:30–11:00 or 14:00–15:30). The draft stays on screen.

Leads live in memory and disappear when the process stops.

## Premiums

Any mention of Mijn VerbouwPremie is **indicative and non-binding**. It is not a confirmation of eligibility or of an amount. Check the official page before using a figure with a customer: <https://www.vlaanderen.be/mijn-verbouwpremie>.

## Prerequisites

- Java 21
- A paid API key only if you want live model replies. Without a key the app still starts and uses canned replies.

Maven is downloaded by the wrapper (`./mvnw`). No database.

## Run

```bash
./mvnw spring-boot:run
```

Open <http://localhost:8080>.

### Environment variables

Configuration is only via environment variables. Copy `.env.example` to `.env` (gitignored) and load it:

```bash
set -a
source .env
set +a
./mvnw spring-boot:run
```

| Variable | Purpose | Default |
| --- | --- | --- |
| `LLM_API_KEY` | API key. Empty = offline demo | empty |
| `LLM_BASE_URL` | OpenAI-compatible host root. The client appends `/v1/chat/completions` | `https://api.x.ai` |
| `LLM_MODEL` | Model id | `grok-4.7` |

Do not put a trailing `/v1` on the base URL.

### Grok

```bash
export LLM_API_KEY=your-key
export LLM_BASE_URL=https://api.x.ai
export LLM_MODEL=grok-4.7
./mvnw spring-boot:run
```

### OpenAI

```bash
export LLM_API_KEY=your-key
export LLM_BASE_URL=https://api.openai.com
export LLM_MODEL=gpt-4o-mini
./mvnw spring-boot:run
```

The header shows whether a model is active or the app is in offline mode. If a call fails, that lead falls back to a canned reply and the page says so.

## Cost

With a paid key, one quote or one follow-up is a short prompt and a short answer: typically a few cents or less, depending on the model price. Check the provider's pricing. Offline mode makes no calls.

## Tests

```bash
./mvnw verify
```

Tests mock the chat client or run in offline mode. They do not need an API key. GitHub Actions runs the same command.

## Limitations

- Demo only. No login on the installer board. Do not put it on the public internet.
- No email, no CRM, no real calendar, no persistent database.
- The score is a writing aid for the interview, not a credit decision. In offline mode, 60 and above is labelled serious.
- Premium text can be wrong or outdated. The official site wins.
- Structured output depends on the model returning JSON the converter can read. A bad response becomes the canned fallback.
