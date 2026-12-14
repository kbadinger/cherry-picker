# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

**Repository**: https://github.com/kbadinger/cherry-picker

## Overview

This is a legacy Java-based stock trading analysis system called "Cherry Picker" (CP) from 2006-2007. The system retrieves stock price data from a SQL Server database, performs forecasting using various statistical models, and generates multi-page PDF reports with time-series charts.

**Status**: Historical archive (2006-2007) - educational purposes only. Not suitable for production use.

## Core Components

### CpCharting.java (javajars/)
Generates PDF reports with time-series charts using JFreeChart and iText libraries. Creates multi-page PDF documents with:
- Stock price time-series charts (4 charts per page)
- Markers for min/max points
- Bookmarks for navigation
- Connects to SQL Server database: `jdbc:microsoft:sqlserver://localhost:1433;databasename=cp`
- Queries `cp_chartvalues` table for chart data
- Outputs to `c:\cpcharts*.pdf`

### CpForecasting.java (javajars/)
Implements multiple forecasting algorithms using the OpenForecast library:
- Simple Exponential Smoothing (SES)
- Double Exponential Smoothing (DES)
- Moving Average Models (MAM/MAS)
- Weighted Moving Average (WMA/WSA)
- Polynomial Regression (BRR)

Reads from `cp_processed_results` table where `type_key = 'maxCleanPrice'` and writes forecasts to `cp_processed_results_st`.

## Database Configuration

**Default Connection:**
- Server: `localhost:1433` (CpCharting) or `kbad_lp2:1433` (CpForecasting)
- Database: `cp` or `cherrypicker`
- Auth: SQL Server authentication (credentials in source)

**Key Tables:**
- `cp_chartvalues` - Raw chart data with columns: gain, chartgroup, entrydate, trandate, symbol, type_key, value_value, value_text, ord, maxt, mint, keyord
- `cp_processed_results` - Processed price data with `type_key = 'maxCleanPrice'`
- `cp_processed_results_st` - Forecasting results storage

## Building and Running

### Compilation
```bash
cd javajars
javac -classpath "itext-1.4.3.jar:jfreechart-1.0.1.jar:jcommon-1.0.5.jar:sqljdbc.jar:." CpCharting.java
javac -classpath "OpenForecast-0.4.0.jar:sqljdbc.jar:mssqlserver.jar:msbase.jar:msutil.jar:." CpForecasting.java
```

### Running CpCharting
```bash
cd javajars
java -classpath "itext-1.4.3.jar;jfreechart-1.0.1.jar;jcommon-1.0.5.jar;sqljdbc.jar;servlet.jar;." CpCharting [output_filename_prefix]
```
Default output: `c:\cpcharts1.pdf`, `c:\cpcharts2.pdf`, etc. (100 pages per file)

### Running CpForecasting
```bash
cd javajars
java -classpath "OpenForecast-0.4.0.jar;sqljdbc.jar;mssqlserver.jar;msbase.jar;msutil.jar;shiftone-jrat.jar;." CpForecasting <start_date> <end_date>
```
Example: `java -classpath "..." CpForecasting "10/25/05" "10/25/05"`

## Configuration Files

### cpconfig/
Contains hundreds of XML configuration files (using SIXX serialization format) storing:
- Stock symbol evaluations (`CpEvaluation` objects)
- Date-based trading parameters
- Min/max time windows
- Price thresholds (minp, maxp)
- Skip flags for filtering

### cp_process_live.csv
Live trading data with columns: Symbol, Date, Entry Time, Entry Price, Exit Time, Exit Price, and various gain calculations.

## Dependencies

**Chart Generation (CpCharting):**
- iText 1.4.3 - PDF generation
- JFreeChart 1.0.1 - Chart rendering
- jcommon 1.0.5 - JFreeChart dependency
- Microsoft SQL Server JDBC Driver 1.0

**Forecasting (CpForecasting):**
- OpenForecast 0.4.0 - Statistical forecasting models
- Microsoft SQL Server JDBC drivers (mssqlserver.jar, msbase.jar, msutil.jar)

All JAR files are located in the `javajars/` directory.

## System Requirements

- Java runtime (tested with Java 1.4/1.5 era)
- SQL Server database access
- Windows environment (hardcoded C:\ paths throughout)
- Write access to C:\ root for PDF output

## Architecture Notes

- **PDF Generation:** Uses page events (PdfPageEventHelper) for headers/footers with page numbering
- **Chart Layout:** 4 charts per page at 560x206 pixels each
- **Batching:** Creates new PDF files after 100 pages to manage file size
- **Forecasting Window:** Uses sliding window approach (10-200 data points depending on model)
- **Real-time Processing:** Processes data sequentially by symbol and transaction date

## Known Issues

- Hardcoded Windows paths (C:\)
- Database credentials in source code
- No configuration file for connection strings
- Legacy JDBC driver (Microsoft's pre-2005 driver)
- No error handling for file I/O operations
- Mixed line ending styles in source files
