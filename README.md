# Email Intelligence & Analytics Platform

An event-driven analytics platform that processes customer emails to generate business insights using AI-powered sentiment analysis and topic clustering.

## Overview

This platform analyzes customer email conversations to provide actionable insights through multi-dimensional sentiment tracking, automatic topic categorization, historical trend analysis, and ML-powered predictions. The architecture is optimized for analytics rather than operational email handling, using an event-driven pipeline with pre-computed metrics for fast dashboard queries.

**Key Capabilities:**
- Multi-dimensional sentiment analysis (frustration, satisfaction, urgency, confusion, politeness)
- Automatic topic clustering and categorization
- Time-series trend visualization
- Predictive insights for customer satisfaction

## Tech Stack

**Backend:** Java 17, AWS Lambda, Spring Boot 3.x, AWS Bedrock (Claude 3 Haiku), DynamoDB, SES, S3, SQS

**Frontend:** React 18, Recharts, Axios

**Build Tools:** Gradle, npm

## Project Structure

```
email-intelligence-platform/
├── lambda-processor/          # Event-driven email processor
│   ├── src/main/java/com/emailinsights/
│   │   ├── processor/        # Lambda handler
│   │   ├── analysis/         # Sentiment & topic analysis
│   │   ├── aggregation/      # Metrics aggregation
│   │   └── model/            # Data models
│   └── build.gradle
│
├── analytics-api/             # Spring Boot REST API
│   ├── src/main/java/com/emailinsights/api/
│   │   ├── AnalyticsController.java
│   │   ├── AnalyticsService.java
│   │   └── config/           # AWS configuration
│   └── build.gradle
│
└── dashboard/                 # React dashboard
    ├── src/
    │   ├── components/       # Chart components
    │   ├── api/              # API client
    │   └── App.jsx
    └── package.json
```

## Quick Start (5 Minutes)

Run the full dashboard with mock data - no AWS required.

### 1. Start the API

```bash
cd analytics-api
./gradlew bootRun --args='--spring.profiles.active=mock'
```

Wait for: `Started EmailIntelligenceApplication` in logs

### 2. Start the Dashboard

```bash
cd dashboard
npm install
npm start
```

Dashboard opens at `http://localhost:3000` with:
- Sentiment trends (30 days of mock data)
- Top topics by frequency
- Email volume charts
- KPI cards

### Troubleshooting

**Port 8080 in use:**
```bash
lsof -i :8080
kill -9 <PID>
```

## Full AWS Deployment

**Prerequisites:**
- Java 17+, Node.js 18+
- AWS Account with Bedrock, SES, S3, DynamoDB, Lambda access
- Gradle 7+

**Lambda Processor:**
```bash
cd lambda-processor
./gradlew build
# Deploy to Lambda with: AWS_REGION, BEDROCK_MODEL_ID
```

**Analytics API:**
```bash
cd analytics-api
# Update application.yml with AWS credentials
./gradlew bootRun
```

**Dashboard:**
```bash
cd dashboard
npm install
echo "REACT_APP_API_URL=http://localhost:8080/api" > .env
npm start
```

### AWS Resources Setup

**DynamoDB Tables:**
- EmailEvents (PK: EmailId, SK: Timestamp)
- SentimentAggregates (PK: MetricType, SK: DateKey)
- TopicClusters (PK: Topic)
- ResponseMetrics (PK: HourBucket, SK: EmailId)
- VolumeMetrics (PK: HourKey)

**Additional:**
- S3 bucket for email storage
- SES configured to save emails to S3
- S3 event notification to SQS
- SQS queue as Lambda trigger

## API Endpoints

**Sentiment:**
- `GET /api/sentiment/trends?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`
- `GET /api/sentiment/stats?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`

**Topics:**
- `GET /api/topics/top?limit=10`
- `GET /api/topics/trends?topic=billing_issue&days=30`

**Volume:**
- `GET /api/volume/daily?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD`

**Insights:**
- `GET /api/insights/predictions`
- `GET /api/dashboard/summary`

**Health:**
- `GET /api/health`

## Architecture

### Why This Design?

**Event-Driven vs Operational:**
This system uses asynchronous event processing (S3 → SQS → Lambda → DynamoDB) rather than synchronous request-response patterns, optimized for analytics throughput rather than operational latency.

**Technology Choices:**

- **Bedrock:** Managed AI for multi-dimensional sentiment analysis and topic extraction without model management
- **DynamoDB:** Time-series optimization with efficient range queries on date keys, high write throughput for burst processing
- **Pre-Aggregation:** Complex write path but much faster dashboard queries - trade write complexity for read performance

**Key Differences from Operational Systems:**
- Analytics focus: Historical aggregates vs current state
- Query patterns: Time-range scans vs point lookups
- Latency: Seconds acceptable vs milliseconds required
- Data model: Pre-computed metrics vs transactional records

## Testing

**Mock Data Demo (No AWS):**
```bash
cd analytics-api
./gradlew bootRun --args='--spring.profiles.active=mock'
```

**Unit Tests:**
```bash
# Backend
cd lambda-processor && ./gradlew test
cd analytics-api && ./gradlew test

# Frontend
cd dashboard && npm test
```

**API Testing:**
```bash
curl http://localhost:8080/api/health
curl http://localhost:8080/api/dashboard/summary
```

## Configuration

**Lambda:**
```bash
AWS_REGION=us-east-1
BEDROCK_MODEL_ID=anthropic.claude-3-haiku-20240307-v1:0
```

**API (application.yml):**
```yaml
aws:
  region: us-east-1
  dynamodb:
    tables:
      sentiment-aggregates: SentimentAggregates
      topic-clusters: TopicClusters
```

**Dashboard (.env):**
```bash
REACT_APP_API_URL=http://localhost:8080/api
```

## License

MIT License

---

Built as a demonstration of analytics platform architecture using modern AWS services and AI.
