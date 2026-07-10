# ReconIQ Dashboard - Quick Start Guide

## 🚀 Getting Started

### Prerequisites
- Backend running on `http://localhost:8080`
- Frontend running on `http://localhost:3000`

### Login Credentials
- **Email:** `admin@reconiq.com`
- **Password:** `password` (8 characters minimum)

---

## 📍 Navigation Overview

### Main Navigation (Sidebar)
The sidebar on the left provides access to all major sections:

1. **Dashboard** - Overview and analytics
2. **Transactions** - View all transactions
3. **Jobs** - Monitor reconciliation jobs
4. **Exceptions** - Review and resolve discrepancies
5. **Rules Engine** - Configure matching rules
6. **Reports** - Generate and download reports
7. **Audit Logs** - Track system activities
8. **Users** - Manage user accounts
9. **Settings** - System configuration

### Sidebar Features
- Click the **X** button to collapse sidebar (icon-only mode)
- Click the **Menu** icon to expand it back
- Active page is highlighted in blue
- User profile at the bottom with logout option

---

## 🎯 Dashboard Features

### 1. **Filter Bar** (Top Section)
Apply filters to all dashboard data:
- **Date Range:** Last 7/30/90 days, This Year, or Custom
- **Source System:** All, Bank A, Bank B, ERP, Payment Gateway
- **Job Status:** All, Completed, Processing, Failed, Pending
- Click "Apply Filters" to refresh data

### 2. **KPI Cards** (8 Metrics)
Visual overview of key metrics with:
- Current value (large number)
- Trend indicator (↑ up, ↓ down)
- % change from previous period
- Mini sparkline chart
- Color coding (green = good, red = attention needed)

**Available Metrics:**
- Total Transactions
- Match Rate
- Total Volume
- Exceptions
- Exception Rate
- Matched Count
- Unmatched Count
- Critical Issues

### 3. **Alerts Panel**
Shows system notifications:
- **Critical** (red) - Urgent issues requiring immediate attention
- **Warning** (yellow) - Important but not critical
- **Info** (blue) - General information

### 4. **Charts Section** (4 Interactive Charts)

#### a) **Transaction Trends**
- Area chart showing matched vs unmatched over time
- Green area = matched transactions
- Red area = unmatched transactions
- Hover to see exact values

#### b) **Match Distribution**
- Pie chart showing overall match ratio
- Percentage labels on each segment
- Legend at bottom

#### c) **Exception Types**
- Bar chart categorizing exceptions
- Shows count for each exception type
- Orange bars for visibility

#### d) **Volume Trend**
- Line chart showing transaction volume over time
- Currency formatted (SAR)
- Blue line with data points

### 5. **Recent Activity Feed**
Timeline of recent events:
- Job completions/failures
- File uploads
- Exception resolutions
- User actions
- Timestamps for each activity

### 6. **Quick Actions**
6 color-coded action buttons:
- **Upload File** (Blue) → Go to upload page
- **Start Reconciliation** (Green) → Create new job
- **View Exceptions** (Orange) → Open exceptions page
- **Create Rules** (Purple) → Access rules engine
- **Generate Reports** (Indigo) → Reports page
- **View Transactions** (Teal) → Transactions list

### 7. **Recent Jobs Table**
Shows latest reconciliation jobs with:
- Job ID (clickable for details)
- File name
- Status badge with icon
- Progress bar (color-coded)
- Matched/Total records
- Started timestamp
- "View" button for details

---

## 📄 Page-by-Page Guide

### **Transactions Page** (`/transactions`)
**Purpose:** View and search all transactions

**Features:**
- Search bar (top left)
- Status filter dropdown
- "More Filters" button for advanced filtering
- "Export CSV" button
- Transaction table with columns:
  - ID, Date, Reference, Description, Amount, Source, Status
- Color-coded status badges
- Pagination controls
- Click any row to view details

**How to Use:**
1. Type in search bar to find specific transactions
2. Use status filter to show only Matched/Unmatched/Pending
3. Click "Export CSV" to download data
4. Click any row for detailed view

---

### **Exceptions Page** (`/exceptions`)
**Purpose:** Review and resolve reconciliation exceptions

**Features:**
- Search exceptions
- Filter by severity (Critical, High, Medium, Low)
- Exception cards showing:
  - Exception type and reason
  - Source vs Target values
  - Difference amount
  - Created timestamp
- Action buttons: Comment, Resolve, Ignore
- "Bulk Resolve" option
- "Export Report" button

**How to Use:**
1. Review each exception card
2. Compare Source vs Target values
3. Click "Resolve" if issue is fixed
4. Click "Ignore" if intentional difference
5. Click "Comment" to add notes
6. Use severity filter to prioritize critical issues

---

### **Jobs Page** (`/jobs`)
**Purpose:** Monitor reconciliation job execution

**Features:**
- "New Job" button (redirects to upload)
- Status filter dropdown
- Job cards with:
  - File name and job ID
  - Status badge (Completed, Processing, Failed, Pending)
  - Progress bar (percentage)
  - Stats grid (Total, Matched, Exceptions, Match Rate)
  - Started/Completed timestamps
- Action buttons:
  - "View Details" - See job logs
  - "Retry" - Rerun failed jobs
  - "Download" - Get results for completed jobs

**How to Use:**
1. Click "New Job" to start new reconciliation
2. Filter by status to find specific jobs
3. Monitor progress bars for active jobs
4. Click "View Details" to see execution logs
5. Click "Retry" to rerun failed jobs
6. Click "Download" to export completed job results

---

### **Rules Engine Page** (`/rules`)
**Purpose:** Configure matching rules for reconciliation

**Features:**
- "Create Rule" button
- Rule list with:
  - Priority number (#1, #2, #3)
  - Enable/disable toggle (power icon)
  - Rule name and description
  - Edit and Delete buttons

**Sample Rules:**
- Exact Amount Match
- Reference Number Match (95% similarity)
- Date Tolerance (±2 days)

**How to Use:**
1. Click "Create Rule" to add new matching logic
2. Set priority by drag/drop or numbering
3. Click power icon to enable/disable rule
4. Click Edit to modify rule conditions
5. Click Delete to remove rule
6. Rules execute in priority order

---

### **Upload Page** (`/upload`)
**Purpose:** Upload CSV files for reconciliation

**Features:**
- Drag & drop upload zone
- "Browse Files" button
- File preview list with:
  - File name and size
  - Remove button (X icon)
- "Start Upload" button
- "Clear All" button
- Upload Guidelines sidebar:
  - Required format (CSV)
  - Required columns
  - File size limit (10MB)
  - "Download Template" button

**How to Use:**
1. **Option A:** Drag CSV file(s) into the upload zone
2. **Option B:** Click "Browse Files" and select files
3. Review selected files in the list
4. Click X on any file to remove it
5. Click "Start Upload" to begin processing
6. Click "Clear All" to remove all files
7. Download template if unsure of format

**Required CSV Columns:**
- Date
- Reference
- Amount
- Description

---

### **Reports Page** (`/reports`)
**Purpose:** Generate reconciliation reports

**Available Reports:**
1. **Daily Reconciliation Summary** (PDF/CSV)
2. **Exception Analysis Report** (PDF/Excel)
3. **Match Rate Trends** (PDF/CSV)
4. **Audit Trail Report** (PDF/CSV)

**How to Use:**
1. Click "Generate" on any report card
2. Select date range (if prompted)
3. Choose format (PDF/CSV/Excel)
4. Download generated report

---

### **Audit Logs Page** (`/audit`)
**Purpose:** Track all system activities

**Features:**
- Activity timeline
- Each entry shows:
  - Action description
  - User who performed it
  - Timestamp
  - Activity type badge

**How to Use:**
1. Review activity log chronologically
2. Filter by user or date (coming soon)
3. Click on entry for full details

---

### **Users Page** (`/users`)
**Purpose:** Manage user accounts and permissions

**Features:**
- "Invite User" button
- User table with:
  - Name, Email, Role, Status
  - Edit and Delete actions
- Role badges (Admin, Analyst)
- Status badges (Active, Inactive)

**How to Use:**
1. Click "Invite User" to add new user
2. Enter email and assign role
3. Click Edit to modify user details
4. Click Delete to remove user
5. Manage permissions per role

---

### **Settings Page** (`/settings`)
**Purpose:** Configure system preferences

**Sections:**

1. **General Settings**
   - Default Currency (SAR, USD, EUR)
   - Date Format (DD/MM/YYYY, MM/DD/YYYY, YYYY-MM-DD)
   - Timezone (Asia/Riyadh, UTC, etc.)

2. **Notification Settings**
   - Email notifications for job completion
   - Alerts on high exception rates
   - Daily reconciliation summary

**How to Use:**
1. Select preferences from dropdowns
2. Check/uncheck notification options
3. Click "Save Changes" to apply

---

## 🎨 UI Elements Guide

### **Status Badges**
- **Green** - Success/Completed/Matched
- **Red** - Failed/Critical/Unmatched
- **Yellow** - Warning/Pending
- **Blue** - Info/Processing

### **Icons**
- **CheckCircle** ✓ - Success/Completion
- **XCircle** ✗ - Error/Failure
- **AlertTriangle** ⚠ - Warning/Exception
- **PlayCircle** ▶ - Job/Processing
- **Upload** ↑ - File upload
- **Download** ↓ - Export/Download

### **Hover Effects**
- Cards: Shadow increases
- Buttons: Background darkens
- Rows: Background lightens
- Quick actions: Scale up slightly

---

## 💡 Tips & Best Practices

1. **Use Filters**: Apply date range and system filters to focus on relevant data
2. **Monitor Alerts**: Check alerts panel daily for critical issues
3. **Prioritize Exceptions**: Sort by severity to handle critical issues first
4. **Track Jobs**: Monitor job progress regularly for failures
5. **Review Rules**: Keep matching rules up-to-date for better accuracy
6. **Generate Reports**: Schedule regular reports for stakeholders
7. **Check Audit Logs**: Review user activities for compliance

---

## 🔧 Troubleshooting

### Dashboard not loading?
- Check backend is running on port 8080
- Verify authentication token is valid
- Try logging out and back in

### Charts not displaying?
- Wait for data to load (spinner will show)
- Refresh page if stuck
- Check browser console for errors

### Upload failing?
- Ensure file is CSV format
- Check file size < 10MB
- Verify required columns are present
- Download template and compare

---

## 📞 Support

For technical issues or questions:
- Check documentation in `/DASHBOARD_IMPLEMENTATION_COMPLETE.md`
- Review console logs for errors
- Contact system administrator

---

**Enjoy using ReconIQ Dashboard! 🚀**

