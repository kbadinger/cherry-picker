# Configuration Guide

## Overview

Cherry Picker uses XML configuration files stored in the `cpconfig/` directory. These files use the SIXX (Smalltalk Instance Exchange) serialization format to store Java objects representing per-symbol trading parameters.

---

## Configuration File Structure

### Location
```
cpconfig/
├── cpeval.xml                          # Main configuration (multiple symbols)
├── cpfilterconfig.xml                  # Filter configurations
├── cpeval.081306.20.11.16.xml         # Timestamped backups
├── cpeval.081406.18.32.53.xml
└── ... (150+ files total)
```

### Naming Convention

Original configuration files use timestamped names:
```
cpeval.MMDDYY.HH.MM.SS.xml
cpfilterconfig.MMDDYY.HH.MM.SS.xml
```

Example: `cpeval.081406.18.32.53.xml` = August 14, 2006, 18:32:53

---

## SIXX Format

### What is SIXX?

SIXX (Smalltalk Instance Exchange) is an XML-based object serialization format. While unusual for a Java project, it allows for human-readable storage of complex object graphs.

### Basic Structure

```xml
<?xml version="1.0"?>
<sixx.object sixx.id="0" sixx.type="Dictionary">
    <sixx.object sixx.id="1" sixx.type="Association">
        <sixx.object sixx.id="2" sixx.name="key" sixx.type="String">
            SYMBOL
        </sixx.object>
        <sixx.object sixx.id="3" sixx.name="value" sixx.type="Dictionary">
            <!-- Symbol-specific configuration -->
        </sixx.object>
    </sixx.object>
</sixx.object>
```

---

## CpEvaluation Object

### Structure

Each stock symbol has a `CpEvaluation` object with these properties:

```xml
<sixx.object sixx.type="CpEvaluation">
    <sixx.object sixx.name="symbol" sixx.type="String">SUPG</sixx.object>
    <sixx.object sixx.name="sdate" sixx.type="String">4/4/06</sixx.object>
    <sixx.object sixx.name="mintime" sixx.type="Timestamp">...</sixx.object>
    <sixx.object sixx.name="maxtime" sixx.type="Timestamp">...</sixx.object>
    <sixx.object sixx.name="skip" sixx.type="True">true</sixx.object>
    <sixx.object sixx.name="minp" sixx.type="Double">5.34d</sixx.object>
    <sixx.object sixx.name="maxp" sixx.type="Double">5.5d</sixx.object>
    <sixx.object sixx.name="lowend" sixx.type="UndefinedObject">nil</sixx.object>
    <sixx.object sixx.name="highend" sixx.type="UndefinedObject">nil</sixx.object>
    <sixx.object sixx.name="maxEntry" sixx.type="UndefinedObject">nil</sixx.object>
</sixx.object>
```

### Field Descriptions

| Field | Type | Purpose | Example |
|-------|------|---------|---------|
| **symbol** | String | Stock ticker | `"SUPG"` |
| **sdate** | String | Evaluation date | `"4/4/06"` |
| **mintime** | Timestamp | Earliest trade time | `10:01:30` |
| **maxtime** | Timestamp | Latest trade time | `10:07:15` |
| **skip** | Boolean | Skip this symbol in processing | `true` / `false` |
| **minp** | Double | Minimum price threshold | `5.34` |
| **maxp** | Double | Maximum price threshold | `5.5` |
| **lowend** | Object | Lower bound (optional) | Usually `nil` |
| **highend** | Object | Higher bound (optional) | Usually `nil` |
| **maxEntry** | Object | Maximum entry point (optional) | Usually `nil` |

### Timestamp Format

```xml
<sixx.object sixx.type="Timestamp">
    <sixx.object sixx.name="year" sixx.type="SmallInteger">1900</sixx.object>
    <sixx.object sixx.name="month" sixx.type="SmallInteger">1</sixx.object>
    <sixx.object sixx.name="day" sixx.type="SmallInteger">1</sixx.object>
    <sixx.object sixx.name="hour" sixx.type="SmallInteger">10</sixx.object>
    <sixx.object sixx.name="minute" sixx.type="SmallInteger">1</sixx.object>
    <sixx.object sixx.name="second" sixx.type="SmallInteger">30</sixx.object>
    <sixx.object sixx.name="millisecond" sixx.type="SmallInteger">0</sixx.object>
</sixx.object>
```

**Note**: The year `1900` with date `1/1` indicates that only the time component is significant.

---

## Complete Example

### Sample Configuration for Symbol "SUPG"

```xml
<sixx.object sixx.id="0" sixx.type="Dictionary">
    <sixx.object sixx.id="1" sixx.type="Association">
        <!-- Key: Stock Symbol -->
        <sixx.object sixx.id="2" sixx.name="key" sixx.type="String">SUPG</sixx.object>

        <!-- Value: Dictionary of evaluations by date -->
        <sixx.object sixx.id="3" sixx.name="value" sixx.type="Dictionary">
            <sixx.object sixx.id="7" sixx.type="Association">
                <!-- Key: Date -->
                <sixx.object sixx.id="8" sixx.name="key" sixx.type="String">4/4/06</sixx.object>

                <!-- Value: CpEvaluation object -->
                <sixx.object sixx.id="9" sixx.name="value" sixx.type="CpEvaluation">
                    <sixx.object sixx.id="10" sixx.name="symbol" sixx.type="String">SUPG</sixx.object>
                    <sixx.object sixx.id="11" sixx.name="sdate" sixx.type="String">4/4/06</sixx.object>

                    <!-- Minimum time: 10:01:30 -->
                    <sixx.object sixx.id="12" sixx.name="mintime" sixx.type="Timestamp">
                        <sixx.object sixx.id="13" sixx.name="year" sixx.type="SmallInteger">1900</sixx.object>
                        <sixx.object sixx.id="14" sixx.name="month" sixx.type="SmallInteger">1</sixx.object>
                        <sixx.object sixx.idref="14" sixx.name="day"></sixx.object>
                        <sixx.object sixx.id="15" sixx.name="hour" sixx.type="SmallInteger">10</sixx.object>
                        <sixx.object sixx.id="16" sixx.name="minute" sixx.type="SmallInteger">1</sixx.object>
                        <sixx.object sixx.id="17" sixx.name="second" sixx.type="SmallInteger">30</sixx.object>
                        <sixx.object sixx.id="18" sixx.name="millisecond" sixx.type="SmallInteger">0</sixx.object>
                        <sixx.object sixx.id="19" sixx.name="cachedSeconds" sixx.type="UndefinedObject">nil</sixx.object>
                    </sixx.object>

                    <!-- Maximum time: 10:07:15 -->
                    <sixx.object sixx.id="20" sixx.name="maxtime" sixx.type="Timestamp">
                        <sixx.object sixx.idref="13" sixx.name="year"></sixx.object>
                        <sixx.object sixx.idref="14" sixx.name="month"></sixx.object>
                        <sixx.object sixx.idref="14" sixx.name="day"></sixx.object>
                        <sixx.object sixx.idref="15" sixx.name="hour"></sixx.object>
                        <sixx.object sixx.id="21" sixx.name="minute" sixx.type="SmallInteger">7</sixx.object>
                        <sixx.object sixx.id="22" sixx.name="second" sixx.type="SmallInteger">15</sixx.object>
                        <sixx.object sixx.idref="18" sixx.name="millisecond"></sixx.object>
                        <sixx.object sixx.idref="19" sixx.name="cachedSeconds"></sixx.object>
                    </sixx.object>

                    <sixx.object sixx.id="23" sixx.name="skip" sixx.type="True">true</sixx.object>
                    <sixx.object sixx.id="24" sixx.name="minp" sixx.type="Double">5.34d</sixx.object>
                    <sixx.object sixx.id="25" sixx.name="maxp" sixx.type="Double">5.5d</sixx.object>
                    <sixx.object sixx.idref="19" sixx.name="lowend"></sixx.object>
                    <sixx.object sixx.idref="19" sixx.name="highend"></sixx.object>
                    <sixx.object sixx.idref="19" sixx.name="maxEntry"></sixx.object>
                </sixx.object>
            </sixx.object>
        </sixx.object>
    </sixx.object>
</sixx.object>
```

### Interpretation

This configuration says:
- Symbol: **SUPG**
- Date: **April 4, 2006**
- Trading window: **10:01:30 to 10:07:15** (approximately 6 minutes)
- Price range: **$5.34 to $5.50**
- Skip: **true** (this symbol should be skipped in processing)

**Use Case**: This likely represents a completed trade that should be excluded from future backtesting but preserved for historical records.

---

## Usage in Code

### How Configurations Were Used

The Java code does **not** directly read these XML files. Instead:

1. Configurations were likely loaded into a Smalltalk environment
2. Human operators reviewed trading opportunities
3. System parameters were adjusted based on observations
4. Results were fed back into the forecasting system

**Evidence**: No XML parsing code exists in `CpCharting.java` or `CpForecasting.java`.

### Purpose

These configurations served as:
- **Trading journal**: Record of evaluated opportunities
- **Parameter tuning**: Symbol-specific thresholds
- **Backtesting filters**: Which symbols/dates to include/exclude
- **Historical record**: What was considered on each date

---

## Configuration Strategies

### Skip Flag Usage

```
skip = true  → Symbol had issues (bad data, unexpected behavior, etc.)
skip = false → Symbol is valid for processing
```

### Time Windows

```
mintime = 10:01:30, maxtime = 10:07:15
```

This represents the optimal trading window identified through:
- Observation of past patterns
- Volume analysis (high volume = better fills)
- Volatility patterns (entry during consolidation)

### Price Thresholds

```
minp = 5.34, maxp = 5.50
```

Represents:
- **minp**: Observed low of day (entry signal)
- **maxp**: Observed high of day (exit signal)
- **Spread**: $0.16 or ~3% gain potential

---

## Modern Equivalent

If reimplementing today, use:

### JSON Format

```json
{
  "symbol": "SUPG",
  "date": "2006-04-04",
  "trading_window": {
    "start": "10:01:30",
    "end": "10:07:15"
  },
  "price_thresholds": {
    "min": 5.34,
    "max": 5.50
  },
  "skip": true,
  "metadata": {
    "reason_for_skip": "Low volume, wide spread",
    "created_at": "2006-04-04T18:32:53Z",
    "created_by": "system"
  }
}
```

### YAML Format

```yaml
symbol: SUPG
date: 2006-04-04
trading_window:
  start: "10:01:30"
  end: "10:07:15"
price_thresholds:
  min: 5.34
  max: 5.50
skip: true
metadata:
  reason_for_skip: "Low volume, wide spread"
  created_at: "2006-04-04T18:32:53Z"
```

### Database Storage

```sql
CREATE TABLE symbol_configurations (
    symbol VARCHAR(10),
    eval_date DATE,
    min_time TIME,
    max_time TIME,
    min_price DECIMAL(10,2),
    max_price DECIMAL(10,2),
    skip BOOLEAN DEFAULT FALSE,
    skip_reason VARCHAR(200),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (symbol, eval_date)
);
```

---

## File Management

### Backup Strategy

The repository contains 150+ configuration files with timestamps, suggesting:

1. **Automatic backups** before each modification
2. **Manual saves** after evaluating trading opportunities
3. **Version history** preserved through filenames

### Original Workflow

```
1. Human evaluates trading opportunity
   ↓
2. Updates cpeval.xml with new symbol/date
   ↓
3. System creates timestamped backup
   ↓
4. Forecasting runs use latest cpeval.xml
   ↓
5. Results inform next evaluation
```

---

## Historical Context

### Why SIXX Format?

**Possible reasons** for using SIXX:

1. **Tool availability**: A Smalltalk-based GUI tool may have been used for configuration management
2. **Object persistence**: SIXX preserves object references and complex structures
3. **Human readability**: XML format allowed manual editing if needed
4. **Learning exercise**: Experimenting with different serialization formats

**Modern opinion**: This was unusual even in 2006. Standard choices would have been:
- Java Serialization
- Properties files
- XML with JAXB
- Simple text files

### Evolution

```
2006: Custom XML formats, manual parsing
2010: JSON becomes standard for configuration
2015: YAML gains popularity
2020: TOML, HOCON, and environment variables
2025: GitOps with k8s ConfigMaps, Secrets
```

---

## Troubleshooting

### Issue: Cannot Parse Configuration Files

**Problem**: The Java code doesn't actually parse these XML files.

**Solution**: These were likely used by an external tool (possibly Smalltalk-based) for manual configuration management.

### Issue: Understanding Object References

**Problem**: `sixx.idref` makes reading difficult.

**Explanation**: SIXX uses ID/IDREF to avoid duplicating data:

```xml
<sixx.object sixx.id="14" sixx.name="month" sixx.type="SmallInteger">1</sixx.object>
<!-- Later: -->
<sixx.object sixx.idref="14" sixx.name="day"></sixx.object>  <!-- References "1" -->
```

### Issue: Too Many Files

**Problem**: 150+ configuration files are overwhelming.

**Solution**: Focus on:
- `cpeval.xml` - Main configuration
- `cpfilterconfig.xml` - Filter settings
- Ignore timestamped backups unless investigating history

---

## Summary

- **Format**: SIXX (XML-based object serialization)
- **Location**: `cpconfig/` directory (150+ files)
- **Purpose**: Per-symbol trading parameters and historical journal
- **Usage**: Not directly parsed by Java code; likely used by external tool
- **Key Fields**: symbol, date, time window, price thresholds, skip flag

**Modern Alternative**: JSON/YAML configuration files or database storage with audit trail.

---

**Last Updated**: 2025 (for historical archive documentation)
**Original Format**: SIXX XML (2006-2007)
**Status**: Historical reference - Modern systems should use JSON/YAML/database
