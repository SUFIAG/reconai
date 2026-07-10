# ReconIQ Rules Engine - Complete Implementation Guide

## Overview
The Rules Engine is a critical component of the ReconIQ reconciliation platform that defines how transactions are matched across different data sources. This document outlines the complete business requirements and implementation.

## Business Requirements

### 1. Core Functionality ✅ IMPLEMENTED

#### Rule Creation
- **Create new matching rules** with:
  - Rule name (required)
  - Description
  - Rule type (Exact Match, Fuzzy Match, Tolerance Match, Custom)
  - Priority (determines execution order)
  - Enabled/disabled status
  - Matching conditions

#### Rule Management
- **Edit existing rules** - Modify any rule property
- **Delete rules** - Remove rules with confirmation dialog
- **Toggle rules** - Enable/disable without deleting
- **Reorder rules** - Change priority (rules execute in priority order)

### 2. Rule Types

#### a) Exact Match
**Purpose:** Match transactions that are completely identical
**Use Cases:**
- Same amount and currency
- Identical reference numbers
- Exact date match
**Example:** Bank statement shows $1,000 payment, ERP shows $1,000 invoice

#### b) Fuzzy Match
**Purpose:** Match transactions with partial similarity
**Use Cases:**
- Reference numbers with typos (95% similarity)
- Description text matching
- Vendor names with variations
**Example:** "ACME Corp" matches "ACME Corporation" at 90% similarity

#### c) Tolerance Match
**Purpose:** Match transactions within acceptable variance
**Use Cases:**
- Amount differences (±$0.50 for processing fees)
- Date differences (±2 days for settlement lag)
- Exchange rate variations (±0.5%)
**Example:** Bank shows $100.50, ERP shows $100.00 (within $0.50 tolerance)

#### d) Custom Rules
**Purpose:** Complex matching logic combining multiple conditions
**Use Cases:**
- Multi-field matching (amount + date + partial description)
- Conditional logic (IF-THEN scenarios)
- Organization-specific rules

### 3. Rule Priority System ✅ IMPLEMENTED

**How It Works:**
1. Rules execute in priority order (1 = highest priority)
2. Once a match is found, lower priority rules are skipped for that transaction
3. Users can reorder rules using up/down arrows
4. Priority automatically adjusts when rules are added/removed

**Best Practice:**
- Place most specific rules first (high priority)
- Place broad/general rules last (low priority)
- Keep exact matches at top, fuzzy matches at bottom

### 4. Rule Conditions

Each rule contains one or more conditions:

```typescript
interface RuleCondition {
  field: string;           // What to compare: amount, date, reference, etc.
  operator: string;        // How to compare: EQUALS, CONTAINS, BETWEEN, etc.
  value: string | number;  // What to compare against
  tolerance?: number;      // For numeric ranges
  similarityThreshold?: number; // For fuzzy matching (0-100%)
}
```

**Supported Fields:**
- `amount` - Transaction amount
- `currency` - Transaction currency code
- `transactionDate` - Date of transaction
- `referenceNumber` - Transaction reference/ID
- `description` - Transaction description
- `source` - Source system (Bank, ERP, etc.)
- `accountNumber` - Account identifier
- `vendorName` - Vendor/customer name

**Supported Operators:**
- `EQUALS` - Exact match
- `CONTAINS` - Partial match
- `GREATER_THAN` - Numeric comparison
- `LESS_THAN` - Numeric comparison
- `BETWEEN` - Range match (with tolerance)
- `SIMILARITY` - Fuzzy text match (with threshold)

### 5. User Interface ✅ IMPLEMENTED

#### Main Rules List
- Shows all rules in priority order
- Visual indicators: enabled/disabled status, rule type badges
- Quick actions: toggle, edit, delete
- Priority reordering with up/down arrows
- Rule count and statistics display

#### Create/Edit Modal
- Form fields for all rule properties
- Rule type selector
- Enable/disable checkbox
- Validation for required fields
- Save and cancel actions

#### Delete Confirmation
- Warning dialog before deletion
- Shows rule name being deleted
- Explains impact on reconciliation
- Confirm/cancel options

### 6. Business Logic Rules (Standard Set)

#### Default Rules for Financial Reconciliation:

1. **Exact Amount and Reference Match** (Priority 1)
   - Type: Exact Match
   - Conditions: amount = amount AND reference = reference
   - Use: Perfect matches between systems

2. **Reference Number Match with Date Tolerance** (Priority 2)
   - Type: Tolerance Match
   - Conditions: reference = reference AND date within ±1 day
   - Use: Same transaction with timing differences

3. **Amount Match with Date Tolerance** (Priority 3)
   - Type: Tolerance Match
   - Conditions: amount = amount AND date within ±2 days
   - Use: Settled transactions with delays

4. **Fuzzy Reference Match** (Priority 4)
   - Type: Fuzzy Match
   - Conditions: reference similarity ≥ 95%
   - Use: Handle data entry errors

5. **Amount Tolerance Match** (Priority 5)
   - Type: Tolerance Match
   - Conditions: amount within ±$0.50
   - Use: Banking fees, rounding differences

### 7. What's Missing (Future Enhancements)

#### Backend Implementation
- REST API endpoints for CRUD operations
- Database schema for rules storage
- Rule execution engine
- Rule testing/validation endpoint

#### Advanced Features
- **Rule Groups** - Organize rules by department/process
- **Rule Templates** - Pre-defined patterns for common scenarios
- **Rule Testing** - Dry-run rules against sample data
- **Rule Analytics** - Show which rules match most frequently
- **Rule History** - Track changes to rules over time
- **Multi-condition Builder** - Visual interface for complex conditions
- **Rule Import/Export** - Share rules between environments
- **Rule Approval Workflow** - Require manager approval for rule changes

#### Validation Features
- Prevent conflicting rules
- Warn about overlapping conditions
- Suggest rule optimization
- Performance impact analysis

### 8. API Endpoints (Prepared)

The frontend is ready to integrate with these backend APIs:

```typescript
GET    /api/v1/rules              - List all rules
GET    /api/v1/rules/{id}         - Get rule details
POST   /api/v1/rules              - Create new rule
PUT    /api/v1/rules/{id}         - Update rule
DELETE /api/v1/rules/{id}         - Delete rule
PATCH  /api/v1/rules/{id}/toggle  - Toggle enabled status
PUT    /api/v1/rules/reorder      - Reorder rule priorities
GET    /api/v1/rules/statistics   - Get rule stats
POST   /api/v1/rules/test         - Test rule against data
```

### 9. Data Model

```typescript
interface MatchingRule {
  id: string;
  name: string;
  description: string;
  ruleType: 'EXACT_MATCH' | 'FUZZY_MATCH' | 'TOLERANCE_MATCH' | 'CUSTOM';
  priority: number;
  enabled: boolean;
  conditions: RuleCondition[];
  createdAt: string;
  updatedAt: string;
  createdBy: string;
}
```

### 10. Business Validation Rules

- Rule name must be unique
- Priority must be positive integer
- At least one condition required
- Tolerance values must be reasonable (e.g., ±30 days max)
- Similarity threshold between 0-100%
- Cannot delete system-defined critical rules
- Maximum 50 rules per organization
- Disabled rules don't execute but remain for history

## Summary

✅ **Implemented:**
- Full CRUD operations (Create, Read, Update, Delete)
- Rule toggling (enable/disable)
- Priority reordering
- Visual interface with modals
- Toast notifications for feedback
- Mock data for testing

⚠️ **Pending:**
- Backend API implementation
- Database persistence
- Rule execution engine
- Advanced condition builder
- Rule testing interface
- Analytics and reporting

## Conclusion

The Rules Engine page is now **business-complete** from a UI perspective, providing all essential functionality for managing reconciliation rules. It follows industry best practices for financial reconciliation systems and provides a solid foundation for when the backend APIs are implemented.

The current implementation uses mock data to demonstrate functionality, making it easy to test and validate the user experience before backend integration.

