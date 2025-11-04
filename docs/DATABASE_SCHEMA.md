# Database Schema Documentation

## Overview

Cherry Picker uses Microsoft SQL Server (2000/2005) as its backend database. The system centers around time-series stock price data with three primary tables managing the complete data flow from raw observations through forecasting to chart generation.

**Database Names Used**:
- `cp` (CpCharting.java)
- `cherrypicker` (CpForecasting.java)

---

## Table of Contents

- [Core Tables](#core-tables)
  - [cp_processed_results](#cp_processed_results)
  - [cp_processed_results_st](#cp_processed_results_st)
  - [cp_chartvalues](#cp_chartvalues)
- [Data Flow](#data-flow)
- [Sample Queries](#sample-queries)
- [Indexes and Performance](#indexes-and-performance)
- [DDL Scripts](#ddl-scripts)

---

## Core Tables

### cp_processed_results

**Purpose**: Stores cleaned, processed price observations for forecasting input.

**Used By**: `CpForecasting.java` (reads)

**Schema**:

| Column | Type | Description | Constraints |
|--------|------|-------------|-------------|
| `symbol` | VARCHAR(10) | Stock ticker symbol | NOT NULL |
| `entrydate` | DATETIME | Timestamp of observation (millisecond precision) | NOT NULL |
| `trandate` | DATETIME | Trading session date (date only) | NOT NULL |
| `value_value` | FLOAT | Price observation (cleaned price) | NOT NULL |
| `type_key` | VARCHAR(50) | Data type identifier | NOT NULL |
| `timeposition` | INT | Sequence number within trading day | |

**Key Values**:
- `type_key = 'maxCleanPrice'` - Cleaned maximum price at this timestamp

**Primary Key**: Likely `(symbol, trandate, entrydate, type_key)` (inferred from usage)

**Indexes**: Should include index on `(type_key, trandate, symbol, entrydate)` for query performance

**Example Query**:
```sql
SELECT entrydate, value_value, symbol, trandate, timeposition
FROM cp_processed_results
WHERE type_key = 'maxCleanPrice'
  AND trandate >= CONVERT(DATETIME, '10/25/05')
  AND trandate <= CONVERT(DATETIME, '10/25/05')
ORDER BY symbol, trandate, entrydate;
```

**Typical Row**:
```
symbol: AAPL
entrydate: 2007-01-12 09:33:28.000
trandate: 2007-01-12 00:00:00.000
value_value: 5.53
type_key: maxCleanPrice
timeposition: 1
```

**Data Characteristics**:
- **Granularity**: 15-second intervals (approximately)
- **Volume**: ~240 observations per symbol per trading session (6.5 hours × 4 per minute)
- **Retention**: Historical data from 2005-2007 observed in dataset

---

### cp_processed_results_st

**Purpose**: Stores forecasting outputs from multiple statistical models.

**Used By**:
- `CpForecasting.java` (writes)
- `CpCharting.java` (reads, indirectly via cp_chartvalues)

**Schema**:

| Column | Type | Description | Constraints |
|--------|------|-------------|-------------|
| `symbol` | VARCHAR(10) | Stock ticker symbol | NOT NULL |
| `entrydate` | DATETIME | Observation timestamp that forecast was based on | NOT NULL |
| `trandate` | DATETIME | Trading session date | NOT NULL |
| `value_text` | VARCHAR(200) | Human-readable model description | |
| `value_value` | FLOAT | Forecasted value (price change) | NOT NULL |
| `type_key` | VARCHAR(50) | Model identifier | NOT NULL |
| `bestfitmodel` | VARCHAR(50) | Reserved for model selection (unused) | |
| `ord` | INT | Processing order (always 50 in code) | |
| `chartgroup` | VARCHAR(1) | Chart grouping ('A', 'B', 'C', 'N') | |

**Key Values for type_key**:
- `sesForecast` - Simple Exponential Smoothing predictions
- `desForecast` - Double Exponential Smoothing predictions
- `mamForecast` - Moving Average Model predictions
- `masForecast` - Moving Average Model (shorter period)
- `wmaForecast` - Weighted Moving Average predictions
- `wsaForecast` - Weighted Moving Average (alternative weights)
- `brrForecast` - Polynomial Regression predictions
- `ddmForecast` - Multiple Moving Model using DES

**Chart Groups**:
- `'A'` - DES forecasts (periodstouse=100)
- `'B'` - WMA forecasts (periodstouse=100)
- `'C'` - MAM forecasts (periodstouse=150)
- `'N'` - Standalone forecasts (new chart for each)

**Primary Key**: Likely `(symbol, trandate, entrydate, type_key)` (inferred)

**Example Insert** (from CpForecasting.java:70-85):
```sql
INSERT INTO cp_processed_results_st
(symbol, entrydate, trandate, value_text, value_value, type_key, bestfitmodel, ord, chartgroup)
VALUES
('AAPL', '2007-01-12 09:33:28', '2007-01-12',
 'Weighted Avg with Divergence/Convergence Forecasting',
 0.0234, 'wmaForecast', '', 50, 'B');
```

**Typical Row**:
```
symbol: AAPL
entrydate: 2007-01-12 09:33:28.000
trandate: 2007-01-12 00:00:00.000
value_text: Weighted Avg with Divergence/Convergence Forecasting
value_value: 0.0187699
type_key: wmaForecast
bestfitmodel:
ord: 50
chartgroup: B
```

**Data Characteristics**:
- **Volume**: Multiple forecast rows per observation (one per model)
- **Interpretation**: `value_value` represents expected price change from current level
- **Usage**: Compared against actual outcomes for model evaluation

---

### cp_chartvalues

**Purpose**: Aggregated view of data ready for chart generation, combines actuals with forecasts.

**Used By**: `CpCharting.java` (reads)

**Schema**:

| Column | Type | Description | Constraints |
|--------|------|-------------|-------------|
| `gain` | FLOAT | Realized gain/loss (ex-post) | |
| `chartgroup` | VARCHAR(1) | Chart series grouping | |
| `entrydate` | DATETIME | Observation/forecast timestamp | NOT NULL |
| `value_value` | FLOAT | Price or forecast value | NOT NULL |
| `trandate` | DATETIME | Trading session date | NOT NULL |
| `symbol` | VARCHAR(10) | Stock ticker symbol | NOT NULL |
| `type_key` | VARCHAR(50) | Data type (price or forecast) | NOT NULL |
| `value_text` | VARCHAR(200) | Descriptive label for chart legend | |
| `ord` | INT | Display order within chart | |
| `maxt` | CHAR(1) | 'X' if this is maximum price point | |
| `mint` | CHAR(1) | 'M' if this is minimum price point | |
| `keyord` | INT | Sort key for ordering | |

**Key Query** (from CpCharting.java:146):
```sql
SELECT DISTINCT
  gain, chartgroup, entrydate,
  MIN(value_value) AS value_value,  -- Uses MIN for grouping
  trandate, symbol, type_key, value_text,
  ord, maxt, mint, keyord
FROM cp_chartvalues
GROUP BY
  gain, chartgroup, entrydate, trandate, symbol,
  ord, type_key, value_text, maxt, mint, keyord
ORDER BY
  gain, symbol, trandate, type_key, ord,
  chartgroup, entrydate;
```

**Marker Values**:
- `maxt = 'X'` - Marks maximum price point (red marker on chart)
- `mint = 'M'` - Marks minimum price point (green marker on chart)

**Typical Row**:
```
gain: 0.0187699
chartgroup: B
entrydate: 2007-01-12 09:33:28.000
value_value: 8.18836
trandate: 2007-01-12 00:00:00.000
symbol: ANTP
type_key: wmaForecast
value_text: Weighted Avg Forecast (0.0187699)
ord: 1
maxt:
mint:
keyord: 1
```

**Data Characteristics**:
- **Purpose**: Pre-aggregated for optimal chart generation performance
- **Min/Max Logic**: System identifies optimal entry (min) and exit (max) points
- **Gain Calculation**: Difference between entry and exit prices (percentage)

---

## Data Flow

```
┌─────────────────────────────────────────────────────────────┐
│  Raw Market Data (External Source)                         │
│  • Tick-by-tick price feeds                                │
│  • 15-second aggregations                                   │
└──────────────────┬──────────────────────────────────────────┘
                   │
                   ▼
         ┌─────────────────┐
         │  ETL Process    │ (Not included in archive)
         │  Data Cleaning  │
         └────────┬────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  cp_processed_results                                       │
│  • Cleaned price observations                               │
│  • type_key = 'maxCleanPrice'                              │
│  • Ready for forecasting                                    │
└──────────────────┬──────────────────────────────────────────┘
                   │
                   │ CpForecasting.java reads
                   ▼
         ┌─────────────────────┐
         │  Forecasting Models │
         │  • SES, DES, MAM    │
         │  • WMA, BRR         │
         │  • Rolling windows  │
         └────────┬────────────┘
                  │
                  │ Writes predictions
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  cp_processed_results_st                                    │
│  • Forecasts from all models                                │
│  • type_key = 'sesForecast', 'wmaForecast', etc.           │
│  • Multiple rows per observation                            │
└──────────────────┬──────────────────────────────────────────┘
                   │
                   │ Aggregation query (external)
                   ▼
┌─────────────────────────────────────────────────────────────┐
│  cp_chartvalues                                             │
│  • Combines actuals + forecasts                             │
│  • Adds gain calculations                                   │
│  • Marks min/max points                                     │
│  • Ready for visualization                                  │
└──────────────────┬──────────────────────────────────────────┘
                   │
                   │ CpCharting.java reads
                   ▼
         ┌─────────────────────┐
         │  PDF Generation     │
         │  • JFreeChart       │
         │  • iText            │
         └────────┬────────────┘
                  │
                  ▼
┌─────────────────────────────────────────────────────────────┐
│  cpcharts1.pdf, cpcharts2.pdf, ...                         │
│  • Professional trading reports                             │
│  • 4 charts per page                                        │
│  • Min/max markers                                          │
└─────────────────────────────────────────────────────────────┘
```

---

## Sample Queries

### Get All Observations for a Symbol on a Date

```sql
SELECT
  entrydate,
  value_value AS price,
  timeposition
FROM cp_processed_results
WHERE symbol = 'AAPL'
  AND trandate = '2007-01-12'
  AND type_key = 'maxCleanPrice'
ORDER BY entrydate;
```

### Get All Forecasts for a Specific Observation

```sql
SELECT
  type_key AS model,
  value_text AS description,
  value_value AS forecast,
  chartgroup
FROM cp_processed_results_st
WHERE symbol = 'AAPL'
  AND trandate = '2007-01-12'
  AND entrydate = '2007-01-12 09:33:28'
ORDER BY type_key;
```

### Find Symbols with Highest Gains

```sql
SELECT
  symbol,
  trandate,
  MAX(gain) AS max_gain,
  COUNT(*) AS num_observations
FROM cp_chartvalues
GROUP BY symbol, trandate
HAVING MAX(gain) > 0.02  -- 2% gain threshold
ORDER BY max_gain DESC;
```

### Get Chart Data for Visualization

```sql
-- This is the actual query from CpCharting.java
SELECT DISTINCT
  gain, chartgroup, entrydate,
  MIN(value_value) AS value_value,
  trandate, symbol, type_key, value_text,
  ord, maxt, mint, keyord
FROM cp_chartvalues
WHERE symbol = 'AAPL'
  AND trandate = '2007-01-12'
GROUP BY
  gain, chartgroup, entrydate, trandate, symbol,
  ord, type_key, value_text, maxt, mint, keyord
ORDER BY
  gain, symbol, trandate, type_key, ord,
  chartgroup, entrydate;
```

### Find Min/Max Price Points

```sql
SELECT
  symbol,
  trandate,
  entrydate,
  value_value,
  CASE
    WHEN maxt = 'X' THEN 'Maximum'
    WHEN mint = 'M' THEN 'Minimum'
  END AS price_point
FROM cp_chartvalues
WHERE (maxt = 'X' OR mint = 'M')
  AND symbol = 'AAPL'
  AND trandate = '2007-01-12'
ORDER BY entrydate;
```

### Compare Actual vs Forecasted Values

```sql
WITH Actuals AS (
  SELECT symbol, trandate, entrydate, value_value
  FROM cp_processed_results
  WHERE type_key = 'maxCleanPrice'
),
Forecasts AS (
  SELECT symbol, trandate, entrydate, type_key, value_value AS forecast
  FROM cp_processed_results_st
)
SELECT
  a.symbol,
  a.entrydate,
  a.value_value AS actual_price,
  f.type_key AS forecast_model,
  f.forecast AS predicted_change,
  a.value_value + f.forecast AS predicted_price
FROM Actuals a
JOIN Forecasts f
  ON a.symbol = f.symbol
  AND a.trandate = f.trandate
  AND a.entrydate = f.entrydate
WHERE a.symbol = 'AAPL'
  AND a.trandate = '2007-01-12'
ORDER BY a.entrydate, f.type_key;
```

---

## Indexes and Performance

### Recommended Indexes

```sql
-- cp_processed_results
CREATE INDEX idx_processed_type_date_symbol
ON cp_processed_results (type_key, trandate, symbol, entrydate);

CREATE INDEX idx_processed_symbol_date
ON cp_processed_results (symbol, trandate, entrydate);

-- cp_processed_results_st
CREATE INDEX idx_forecasts_symbol_date_type
ON cp_processed_results_st (symbol, trandate, type_key, entrydate);

CREATE INDEX idx_forecasts_chartgroup
ON cp_processed_results_st (chartgroup, type_key, trandate);

-- cp_chartvalues
CREATE INDEX idx_charts_gain_symbol
ON cp_chartvalues (gain, symbol, trandate, type_key);

CREATE INDEX idx_charts_symbol_date
ON cp_chartvalues (symbol, trandate, chartgroup, entrydate);

CREATE INDEX idx_charts_minmax
ON cp_chartvalues (maxt, mint, symbol, trandate)
WHERE maxt = 'X' OR mint = 'M';  -- Filtered index
```

### Query Performance Notes

1. **CpForecasting Query** (runs once per execution):
   - Full table scan of cp_processed_results filtered by date range
   - Sequential processing by symbol → optimal for batch operations
   - Index on `(type_key, trandate, symbol)` critical for performance

2. **CpCharting Query** (processes entire dataset):
   - Complex aggregation with GROUP BY and ORDER BY
   - Benefits from covering index on commonly filtered columns
   - Consider materialized view if frequently regenerating charts

3. **Optimization Opportunities**:
   - Partition tables by trandate (monthly or quarterly)
   - Archive old data to separate tables
   - Use table compression for historical data
   - Implement connection pooling (not in original code)

---

## DDL Scripts

### Database Creation

```sql
-- Create database
CREATE DATABASE cherrypicker;
GO

USE cherrypicker;
GO
```

### Table Creation

```sql
-- Table: cp_processed_results
CREATE TABLE cp_processed_results (
    symbol VARCHAR(10) NOT NULL,
    entrydate DATETIME NOT NULL,
    trandate DATETIME NOT NULL,
    value_value FLOAT NOT NULL,
    type_key VARCHAR(50) NOT NULL,
    timeposition INT,

    CONSTRAINT PK_cp_processed_results
    PRIMARY KEY (symbol, trandate, entrydate, type_key)
);

-- Table: cp_processed_results_st
CREATE TABLE cp_processed_results_st (
    symbol VARCHAR(10) NOT NULL,
    entrydate DATETIME NOT NULL,
    trandate DATETIME NOT NULL,
    value_text VARCHAR(200),
    value_value FLOAT NOT NULL,
    type_key VARCHAR(50) NOT NULL,
    bestfitmodel VARCHAR(50),
    ord INT,
    chartgroup VARCHAR(1),

    CONSTRAINT PK_cp_processed_results_st
    PRIMARY KEY (symbol, trandate, entrydate, type_key)
);

-- Table: cp_chartvalues
CREATE TABLE cp_chartvalues (
    gain FLOAT,
    chartgroup VARCHAR(1),
    entrydate DATETIME NOT NULL,
    value_value FLOAT NOT NULL,
    trandate DATETIME NOT NULL,
    symbol VARCHAR(10) NOT NULL,
    type_key VARCHAR(50) NOT NULL,
    value_text VARCHAR(200),
    ord INT,
    maxt CHAR(1),
    mint CHAR(1),
    keyord INT,

    CONSTRAINT PK_cp_chartvalues
    PRIMARY KEY (symbol, trandate, entrydate, type_key, ord)
);
```

### Indexes

```sql
-- Indexes for cp_processed_results
CREATE INDEX idx_processed_type_date_symbol
ON cp_processed_results (type_key, trandate, symbol, entrydate);

-- Indexes for cp_processed_results_st
CREATE INDEX idx_forecasts_symbol_date_type
ON cp_processed_results_st (symbol, trandate, type_key, entrydate);

CREATE INDEX idx_forecasts_chartgroup
ON cp_processed_results_st (chartgroup, type_key, trandate);

-- Indexes for cp_chartvalues
CREATE INDEX idx_charts_gain_symbol
ON cp_chartvalues (gain, symbol, trandate, type_key);

CREATE INDEX idx_charts_symbol_date
ON cp_chartvalues (symbol, trandate, chartgroup, entrydate);
```

### Sample Data

```sql
-- Insert sample observation
INSERT INTO cp_processed_results
(symbol, entrydate, trandate, value_value, type_key, timeposition)
VALUES
('AAPL', '2007-01-12 09:33:28.000', '2007-01-12', 5.53, 'maxCleanPrice', 1);

-- Insert sample forecast
INSERT INTO cp_processed_results_st
(symbol, entrydate, trandate, value_text, value_value, type_key, bestfitmodel, ord, chartgroup)
VALUES
('AAPL', '2007-01-12 09:33:28.000', '2007-01-12',
 'Simple Exponential Smoothing Forecast', 0.0150, 'sesForecast', '', 50, 'N');

-- Insert sample chart data
INSERT INTO cp_chartvalues
(gain, chartgroup, entrydate, value_value, trandate, symbol, type_key, value_text,
 ord, maxt, mint, keyord)
VALUES
(0.0187699, 'B', '2007-01-12 09:33:28.000', 5.53, '2007-01-12', 'AAPL',
 'maxCleanPrice', 'Actual Price', 1, NULL, NULL, 1);
```

---

## Data Model Notes

### Temporal Design

The schema uses a dual-timestamp approach:
- **trandate**: Trading session date (date component only)
- **entrydate**: Exact observation timestamp (datetime with milliseconds)

This allows efficient querying by trading day while maintaining precise timing for intraday analysis.

### Forecasting Storage

Forecasts are stored as **delta values** (expected price change) rather than absolute prices:
```
value_value in cp_processed_results_st = Expected Δ Price
```

This design choice:
- ✅ Makes forecast errors easier to calculate
- ✅ Normalizes across different price levels
- ✅ Allows direct comparison of forecast quality
- ❌ Requires recalculation to get absolute predicted price

### Chart Grouping

The `chartgroup` field enables multiple time-series on a single chart:
- **'N'** (None): Each forecast gets its own chart
- **'A', 'B', 'C'**: Multiple forecasts overlaid on same chart

This reduces PDF file size and makes comparisons easier.

### Min/Max Markers

The system identifies optimal trading points:
- **maxt = 'X'**: Maximum price (sell signal)
- **mint = 'M'**: Minimum price (buy signal)

These are calculated ex-post and marked for visual identification on charts.

---

## Historical Context

This schema design reflects 2006-era database practices:

**✅ Good Practices**:
- Normalized structure
- Appropriate use of datetime types
- Logical separation of concerns

**❌ Outdated Practices**:
- No foreign key constraints
- VARCHAR without CHECK constraints
- No default values specified
- No audit columns (created_at, updated_at)
- No soft deletes or history tracking

**🔄 Modern Alternative**:

Today, this would likely use:
- **TimescaleDB** (PostgreSQL extension for time-series)
- **InfluxDB** (purpose-built time-series database)
- **Apache Cassandra** (distributed time-series storage)

With features like:
- Automatic time partitioning
- Compression for historical data
- Continuous aggregates
- Time-based retention policies
- Built-in downsampling

---

## Maintenance Procedures

### Backup Strategy

```sql
-- Full backup (should be daily)
BACKUP DATABASE cherrypicker
TO DISK = 'C:\Backups\cherrypicker_full.bak'
WITH FORMAT;

-- Transaction log backup (hourly)
BACKUP LOG cherrypicker
TO DISK = 'C:\Backups\cherrypicker_log.trn';
```

### Data Retention

```sql
-- Delete old forecasts (keep last 90 days)
DELETE FROM cp_processed_results_st
WHERE trandate < DATEADD(DAY, -90, GETDATE());

-- Archive old observations
INSERT INTO cp_processed_results_archive
SELECT * FROM cp_processed_results
WHERE trandate < DATEADD(DAY, -365, GETDATE());

DELETE FROM cp_processed_results
WHERE trandate < DATEADD(DAY, -365, GETDATE());
```

### Statistics Update

```sql
-- Update statistics for query optimization
UPDATE STATISTICS cp_processed_results;
UPDATE STATISTICS cp_processed_results_st;
UPDATE STATISTICS cp_chartvalues;

-- Rebuild fragmented indexes
ALTER INDEX ALL ON cp_processed_results REBUILD;
ALTER INDEX ALL ON cp_processed_results_st REBUILD;
ALTER INDEX ALL ON cp_chartvalues REBUILD;
```

---

**Last Updated**: 2025 (for historical archive documentation)
**Database Version**: Microsoft SQL Server 2000/2005
**Status**: Historical reference - Schema may need modernization for current use
