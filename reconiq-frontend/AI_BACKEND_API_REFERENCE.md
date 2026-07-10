# ReconIQ AI Backend API Reference

## 🎯 Overview
This document describes the AI endpoints that need to be implemented in the backend to enable the AI Intelligence Engine.

---

## 📋 Required Endpoints

### 1. Get AI Insights
**Endpoint:** `GET /api/v1/ai/insights`  
**Description:** Returns proactive AI insights based on reconciliation data analysis

**Response:**
```json
[
  {
    "id": "string",
    "type": "prediction" | "anomaly" | "suggestion" | "optimization",
    "title": "string",
    "description": "string",
    "confidence": 0-100,
    "impact": "high" | "medium" | "low",
    "actionable": boolean,
    "suggestedAction": "string (optional)",
    "relatedEntityId": "string (optional)",
    "createdAt": "ISO datetime"
  }
]
```

**Business Logic:**
- Analyze recent reconciliation data
- Detect patterns, anomalies, trends
- Generate actionable insights
- Return sorted by impact/confidence

---

### 2. Get Predictive Analytics
**Endpoint:** `GET /api/v1/ai/analytics/predictive`  
**Description:** Returns forecasts and predictions

**Response:**
```json
{
  "exceptionForecast": {
    "tomorrow": 65,
    "nextWeek": 420,
    "trend": "increasing" | "decreasing" | "stable"
  },
  "volumeForecast": {
    "tomorrow": 1200,
    "nextWeek": 7500,
    "confidence": 87
  },
  "riskScore": 23,
  "anomalies": [
    {
      "type": "string",
      "description": "string",
      "severity": "high" | "medium" | "low"
    }
  ]
}
```

**Business Logic:**
- Use historical data to forecast volumes
- Apply time-series analysis (ARIMA, Prophet)
- Calculate risk score based on patterns
- Detect anomalies using statistical methods

---

### 3. Get AI Metrics
**Endpoint:** `GET /api/v1/ai/metrics`  
**Description:** Returns AI performance metrics

**Response:**
```json
{
  "accuracyRate": 94,
  "autoResolutionRate": 68,
  "timeSaved": 127,
  "confidenceAverage": 91
}
```

**Business Logic:**
- Track AI suggestion acceptance rate
- Calculate time saved vs manual processing
- Monitor average confidence scores
- Track auto-resolution success rate

---

### 4. AI Chat
**Endpoint:** `POST /api/v1/ai/chat`  
**Description:** Chat with AI assistant

**Request:**
```json
{
  "message": "string",
  "conversationId": "string (optional)"
}
```

**Response:**
```json
{
  "id": "string",
  "role": "assistant",
  "content": "string",
  "timestamp": "ISO datetime",
  "suggestions": ["string"] // optional
}
```

**Business Logic:**
- Parse user query
- Fetch relevant data from database
- Use LLM (GPT-4, Ollama, etc.) to generate response
- Include quick action suggestions
- Maintain conversation context

**LLM Integration Options:**
- OpenAI GPT-4 API
- Ollama (local, free)
- Google Gemini
- Azure OpenAI

---

### 5. Get Exception AI Suggestion
**Endpoint:** `GET /api/v1/ai/exceptions/{exceptionId}/suggestion`  
**Description:** Get AI suggestion for specific exception

**Response:**
```json
{
  "exceptionId": "string",
  "category": "string",
  "rootCause": "string",
  "resolution": "string",
  "confidence": 0-100,
  "similarCases": 127,
  "autoResolvable": boolean
}
```

**Business Logic:**
- Analyze exception details
- Compare with historical exceptions
- Classify exception type
- Suggest resolution based on past successes
- Calculate confidence score

---

### 6. Get Matching Suggestions
**Endpoint:** `GET /api/v1/ai/matching/suggestions`  
**Description:** Get AI-powered transaction matching suggestions

**Response:**
```json
[
  {
    "transaction1Id": "string",
    "transaction2Id": "string",
    "confidence": 0-100,
    "matchingFields": ["amount", "date", "reference"],
    "reasoning": "string"
  }
]
```

**Business Logic:**
- Find unmatched transactions
- Apply ML fuzzy matching algorithms
- Calculate similarity scores
- Return high-confidence matches
- Explain matching logic

---

### 7. Get Rule Suggestions
**Endpoint:** `GET /api/v1/ai/rules/suggestions`  
**Description:** Get AI-generated matching rule suggestions

**Response:**
```json
[
  {
    "ruleName": "string",
    "ruleType": "FUZZY_MATCH" | "EXACT_MATCH" | "TOLERANCE_MATCH",
    "conditions": [],
    "expectedMatches": 45,
    "confidence": 0-100,
    "basedOnPatterns": ["string"]
  }
]
```

**Business Logic:**
- Analyze failed matches
- Identify patterns in manual matches
- Generate rule suggestions
- Estimate impact
- Explain pattern basis

---

### 8. Validate CSV with AI
**Endpoint:** `POST /api/v1/ai/validate-csv`  
**Description:** Validate CSV and suggest fixes

**Request:** `multipart/form-data` with file

**Response:**
```json
{
  "valid": boolean,
  "issues": [
    {
      "row": 15,
      "field": "amount",
      "issue": "Invalid format: '1,250.00 USD'",
      "suggestion": "Remove currency suffix: '1250.00'"
    }
  ],
  "mappingSuggestions": {
    "Transaction ID": "referenceNumber",
    "Amt": "amount"
  }
}
```

**Business Logic:**
- Parse CSV structure
- Validate data formats
- Detect field mappings
- Suggest corrections
- Check data quality

---

### 9. Auto-Resolve Exceptions
**Endpoint:** `POST /api/v1/ai/exceptions/auto-resolve`  
**Description:** Automatically resolve high-confidence exceptions

**Request:**
```json
{
  "exceptionIds": ["string"]
}
```

**Response:**
```json
{
  "resolved": 12,
  "failed": 3,
  "details": [
    {
      "id": "string",
      "status": "success" | "failed",
      "reason": "string"
    }
  ]
}
```

**Business Logic:**
- Validate confidence threshold (e.g., >95%)
- Apply resolution automatically
- Track success/failure
- Log all auto-resolutions
- Allow manual override

---

## 🔧 Implementation Guide

### Technology Stack Recommendations:

#### Option 1: Python ML Service (Recommended)
```
- Flask/FastAPI for REST API
- scikit-learn for ML models
- pandas for data analysis
- OpenAI SDK for chat
- SQLAlchemy for database
```

#### Option 2: Spring Boot with AI Integration
```
- Spring AI Framework
- Integration with Python ML service
- OpenAI Java SDK
- Direct database access
```

### Sample Implementation (Python):

```python
from fastapi import FastAPI, HTTPException
from openai import OpenAI
import pandas as pd

app = FastAPI()
client = OpenAI(api_key="your-key")

@app.get("/api/v1/ai/insights")
async def get_insights():
    # Fetch recent data
    exceptions = fetch_exceptions_from_db()
    
    # Analyze patterns
    insights = []
    
    # Detect anomalies
    if exception_rate_increased():
        insights.append({
            "id": generate_id(),
            "type": "anomaly",
            "title": "Exception Rate Spike",
            "description": "...",
            "confidence": 92,
            "impact": "high"
        })
    
    return insights

@app.post("/api/v1/ai/chat")
async def chat(request: ChatRequest):
    # Get relevant data
    context = build_context_from_db()
    
    # Call OpenAI
    response = client.chat.completions.create(
        model="gpt-4",
        messages=[
            {"role": "system", "content": f"You are ReconIQ AI. Context: {context}"},
            {"role": "user", "content": request.message}
        ]
    )
    
    return {
        "id": generate_id(),
        "role": "assistant",
        "content": response.choices[0].message.content,
        "timestamp": datetime.now().isoformat()
    }
```

---

## 📊 Database Tables Needed

### ai_insights
```sql
CREATE TABLE ai_insights (
    id VARCHAR(255) PRIMARY KEY,
    type VARCHAR(50),
    title VARCHAR(500),
    description TEXT,
    confidence INT,
    impact VARCHAR(20),
    actionable BOOLEAN,
    suggested_action TEXT,
    related_entity_id VARCHAR(255),
    created_at TIMESTAMP
);
```

### ai_metrics
```sql
CREATE TABLE ai_metrics (
    id VARCHAR(255) PRIMARY KEY,
    metric_type VARCHAR(50),
    metric_value DECIMAL,
    recorded_at TIMESTAMP
);
```

### ai_exception_suggestions
```sql
CREATE TABLE ai_exception_suggestions (
    id VARCHAR(255) PRIMARY KEY,
    exception_id VARCHAR(255),
    category VARCHAR(100),
    root_cause TEXT,
    resolution TEXT,
    confidence INT,
    similar_cases INT,
    auto_resolvable BOOLEAN,
    created_at TIMESTAMP
);
```

---

## 🚀 Quick Start

1. **Set up Python ML service**
   ```bash
   pip install fastapi uvicorn openai pandas scikit-learn sqlalchemy
   ```

2. **Implement one endpoint at a time**
   - Start with `/ai/insights` (easiest)
   - Then `/ai/metrics` (simple aggregations)
   - Then `/ai/chat` (needs LLM)
   - Finally ML-heavy endpoints

3. **Test with frontend**
   - Frontend will gracefully handle missing endpoints
   - Implement incrementally
   - Test each endpoint before moving to next

4. **Add authentication**
   - Use same JWT as main API
   - Validate user permissions
   - Audit all AI actions

---

## 📝 Notes

- Frontend is fully implemented and ready
- All UI components are production-ready
- Graceful degradation when endpoints unavailable
- Start with simple implementations, improve over time
- Track user feedback on AI suggestions
- Retrain models based on acceptance rates

---

## 🎯 Success Metrics

Track these to measure AI effectiveness:
- AI suggestion acceptance rate
- Time saved per user
- Match rate improvement
- Exception resolution time reduction
- User engagement with AI features

---

**Questions?** Check `AI_IMPLEMENTATION_COMPLETE.md` for full architecture details.

