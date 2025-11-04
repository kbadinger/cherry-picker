# Cherry Picker: Automated Stock Trading Analysis System (2006-2007)

**Repository**: [https://github.com/kbadinger/cherry-picker](https://github.com/kbadinger/cherry-picker)

## Executive Summary

Cherry Picker is a Java-based quantitative trading system developed independently in 2006-2007 for analyzing intraday stock price movements and generating trading signals. The system implements multiple statistical forecasting models, processes real-time market data, and produces detailed PDF reports with time-series visualizations.

**Key Achievement**: Built a complete end-to-end quantitative trading pipeline from data acquisition through forecasting to automated report generation, demonstrating early adoption of systematic trading methodologies that have since become industry standard.

---

## System Architecture

### Core Components

#### 1. Data Processing Pipeline
- **Database Integration**: Microsoft SQL Server backend storing tick-by-tick price data
- **Granularity**: 15-second intervals with millisecond precision timestamps
- **Data Tables**:
  - `cp_processed_results`: Cleaned price data (maxCleanPrice)
  - `cp_chartvalues`: Chart-ready time series with metadata
  - `cp_processed_results_st`: Forecasting model outputs
- **Processing Flow**: Raw data → Cleaning → Multiple forecasting models → Signal generation

#### 2. Forecasting Engine (`CpForecasting.java`)
Implements ensemble-based forecasting using multiple statistical models:

**Statistical Models Implemented**:
- **Simple Exponential Smoothing (SES)**: Adaptive forecasting with automatic parameter optimization
- **Double Exponential Smoothing (DES)**: Trend-aware predictions for directional moves
- **Moving Average Models**: Fixed and weighted variants for noise reduction
- **Weighted Moving Average**: Custom weighting schemes emphasizing recent observations
- **Polynomial Regression**: Nonlinear pattern detection

**Technical Implementation**:
```java
// Rolling window approach for adaptive forecasting
if (ctr > (periodstouse + 5)) {
    DataPoint rdp = (DataPoint) observedData.toArray()[0];
    observedData.remove(rdp);  // Remove oldest observation
    // Reindex time series to maintain temporal consistency
}
```

**Key Features**:
- **Sliding Window Processing**: Maintains configurable observation windows (10-200 data points) to adapt to changing market conditions
- **Multi-Horizon Forecasting**: Predicts 5 periods ahead (75 seconds) to allow for trade execution
- **Model-Specific Parameter Tuning**: Different period lengths optimized for each algorithm
- **Batch Processing**: Processes historical data by symbol and date for backtesting
- **Real-time Capability**: Designed for incremental updates as new data arrives

**Custom Weighting Schemes**:
```java
// 50-period weighted average with divergence/convergence detection
double[] default50Weights = {0.0, 0.0, 0.0, ..., 0.0286, ..., 0.0041};
// Front-loaded 10-period weight scheme for rapid response
double[] default10Weights = {0.1754, 0.1754, 0.1754, 0.0877, ...};
```

#### 3. Visualization & Reporting (`CpCharting.java`)
Automated PDF generation system using JFreeChart and iText libraries:

**Features**:
- **Multi-page PDF Reports**: 4 charts per page, 100 pages per file
- **Time-Series Charts**: Intraday price movements with technical markers
- **Min/Max Annotations**: Visual indicators for optimal entry/exit points
- **Bookmark Navigation**: Hierarchical structure for quick symbol lookup
- **Automated Pagination**: Dynamic page numbering and header/footer generation
- **Batch Processing**: Queries entire database and generates comprehensive reports

**Technical Implementation**:
- Custom `PdfPageEventHelper` for consistent page layout
- Graphics2D rendering pipeline for high-quality chart output
- Database-driven chart generation from `cp_chartvalues` table
- Configurable output paths and file naming conventions

---

## Technical Innovations (for 2006)

### 1. Ensemble Forecasting Methodology
Rather than relying on a single predictive model, the system runs multiple algorithms in parallel and stores all predictions. This approach:
- Reduces model-specific bias
- Allows for ex-post model selection based on performance
- Provides forecast diversity for different market regimes

**Modern Context**: This mirrors current machine learning ensemble methods (Random Forests, Gradient Boosting, Stacking), which weren't mainstream in quantitative finance until the 2010s.

### 2. Adaptive Learning via Rolling Windows
The sliding window mechanism automatically discards stale data while incorporating new observations:
```java
// Maintains only the N most recent observations
if (ctr > periodstouse) {
    observedData.remove(oldestDataPoint);
    // Re-index all remaining points
}
```

**Modern Context**: This is fundamental to online learning systems and concept drift detection in machine learning.

### 3. Millisecond-Precision Data Handling
Used JFreeChart's `Millisecond` class for granular timestamp management:
```java
observations.add(new Millisecond(rs.getTimestamp("entrydate")),
                 rs.getFloat("value_value"));
```

**Modern Context**: While high-frequency trading now operates at microsecond scales, 15-second granularity was appropriate for retail systematic trading in 2006.

### 4. Automated Report Generation
The PDF generation system demonstrated early DevOps thinking:
- Fully automated from database query to PDF output
- No manual intervention required
- Scalable to hundreds of stocks and thousands of data points
- Professional-quality output suitable for client presentation

---

## Statistical Methodology

### Forecasting Workflow

1. **Data Acquisition**: Query database for symbol/date range
2. **Observation Window**: Collect N most recent price points
3. **Model Initialization**: Configure each algorithm with optimized parameters
4. **Forecast Generation**: Predict H periods ahead (5 in production)
5. **Delta Calculation**: Compute expected price change from current level
6. **Persistence**: Store forecasts in database for evaluation
7. **Visualization**: Generate charts with min/max markers for trading signals

### Key Algorithms

**Simple Exponential Smoothing (SES)**:
- **Use Case**: Smooth, mean-reverting price action
- **Parameter**: α (smoothing constant) auto-optimized via `getBestFitModel()`
- **Forecast Equation**: F(t+h) = α·y(t) + (1-α)·F(t)

**Double Exponential Smoothing (DES)**:
- **Use Case**: Trending markets with momentum
- **Parameters**: α (level), β (trend)
- **Captures**: Both current level and rate of change

**Weighted Moving Average**:
- **Custom Weights**: Hand-tuned based on empirical observation
- **Recency Bias**: Exponentially decreasing weights for older observations
- **Variants**: 5, 10, 15, 50-period configurations

**Moving Average with Divergence/Convergence**:
- **Queue-Based Implementation**: Fixed-size FIFO buffer
- **Rolling Recalculation**: Maintains temporal consistency as data slides
- **Group Classification**: Different chart groups (A, B, C, N) for model variants

---

## Data Architecture

### Database Schema

**cp_processed_results**:
```
symbol      VARCHAR    Stock ticker
entrydate   DATETIME   Observation timestamp
trandate    DATETIME   Trading session date
value_value FLOAT      Price observation
type_key    VARCHAR    Data type ('maxCleanPrice')
timeposition INT       Sequence within trading day
```

**cp_processed_results_st**:
```
symbol       VARCHAR    Stock ticker
entrydate    DATETIME   Observation timestamp
trandate     DATETIME   Trading session date
value_text   VARCHAR    Model description
value_value  FLOAT      Forecasted value
type_key     VARCHAR    Model identifier (sesForecast, desForecast, etc.)
bestfitmodel VARCHAR    Reserved for model selection
ord          INT        Processing order
chartgroup   VARCHAR    Model variant grouping
```

**cp_chartvalues**:
```
gain        FLOAT      Realized gain (ex-post)
chartgroup  VARCHAR    Chart grouping for multi-series plots
entrydate   DATETIME   Price observation time
value_value FLOAT      Price
trandate    DATETIME   Trading date
symbol      VARCHAR    Stock ticker
type_key    VARCHAR    Data series type
value_text  VARCHAR    Descriptive label
ord         INT        Chart ordering
maxt        CHAR(1)    'X' for maximum price point
mint        CHAR(1)    'M' for minimum price point
keyord      INT        Sort key
```

### Configuration Management

**XML Configuration Files** (`cpconfig/`):
- SIXX serialization format for Java object persistence
- `CpEvaluation` objects containing:
  - Symbol and date identifiers
  - Min/max time windows for trading
  - Price thresholds (minp, maxp)
  - Skip flags for filtering problematic symbols
- 150+ configuration files supporting historical analysis
- Timestamp-based naming for version control

---

## Performance Considerations

### Optimization Techniques

1. **Prepared Statements**: Prevents SQL injection and improves query performance
```java
insertForecast = connection.prepareStatement(
    "insert into cp_processed_results_st (...) values (?, ?, ?, ?, ?, ?, ?, 50, ?)");
```

2. **Batch Processing**: Single database query retrieves all data, reducing connection overhead
```java
String searchUserQuery =
    "select entrydate, value_value, symbol, trandate, timeposition " +
    "from cp_processed_results " +
    "where type_key = 'maxCleanPrice' " +
    "and trandate >= convert(datetime, '" + d1 + "') " +
    "and trandate <= convert(datetime, '" + d2 + "') " +
    "order by symbol, trandate, entrydate";
```

3. **PDF File Splitting**: Creates new files after 100 pages to maintain manageable file sizes

4. **In-Memory Processing**: Maintains DataSet objects in memory for fast model training

### Scalability

- **Symbol Processing**: Sequential processing of multiple stocks
- **Date Range Processing**: Configurable start/end dates for backtesting
- **Model Parallelization**: All models run on same data, suitable for parallel execution
- **Output Volume**: Capable of generating thousands of charts in single execution

---

## Technology Stack

### Core Technologies
- **Language**: Java (1.4/1.5 era)
- **Database**: Microsoft SQL Server 2000/2005
- **JDBC Driver**: Microsoft SQL Server JDBC Driver 1.0

### Libraries & Frameworks

**Data Processing**:
- **OpenForecast 0.4.0**: Statistical forecasting framework
  - Provided: DataSet, DataPoint, ForecastingModel interfaces
  - Models: SimpleExponentialSmoothingModel, DoubleExponentialSmoothingModel, MovingAverageModel, WeightedMovingAverageModel, PolynomialRegressionModel

**Visualization**:
- **JFreeChart 1.0.1**: Professional-quality chart generation
  - Time-series plotting with millisecond precision
  - Customizable markers, annotations, and legends
  - Graphics2D rendering pipeline
- **JCommon 1.0.5**: JFreeChart dependency library

**PDF Generation**:
- **iText 1.4.3**: PDF document creation and manipulation
  - Multi-page document handling
  - Font management and typography
  - Template-based rendering
  - Bookmark/outline generation

**Database Connectivity**:
- Microsoft SQL Server JDBC drivers (mssqlserver.jar, msbase.jar, msutil.jar)
- Connection pooling and transaction management

---

## Development Approach

### Solo Development Achievements

1. **Full-Stack Implementation**: Designed and built every component independently
   - Database schema design
   - Java application architecture
   - Statistical model selection and tuning
   - PDF report design and implementation

2. **Integration Complexity**: Successfully integrated multiple third-party libraries
   - Managed classpath dependencies manually (pre-Maven/Gradle)
   - Navigated inconsistent APIs across libraries
   - Debugged obscure JDBC driver issues

3. **Domain Expertise**: Combined knowledge across multiple domains
   - Statistical time-series analysis
   - Financial market microstructure
   - Database design and optimization
   - Java programming and OOP design
   - PDF generation and data visualization

4. **Production Deployment**: Built a working system, not just a proof-of-concept
   - Handled real market data
   - Generated actionable trading signals
   - Produced professional documentation/reports

---

## Historical Context

### Market Conditions (2006-2007)
- **Pre-Financial Crisis**: Bull market with significant retail participation
- **Technology Access**: Retail traders gaining access to real-time data and APIs
- **Algorithmic Trading**: Institutional adoption of quant strategies, but not yet ubiquitous
- **Transaction Costs**: Commissions ~$7-10/trade (vs $0 today), making frequency-sensitive strategies challenging
- **Market Efficiency**: More exploitable patterns than today's algorithm-dominated markets

### Development Environment
- **IDE**: Likely Eclipse or NetBeans
- **Build Tools**: Manual javac compilation (pre-Maven/Gradle era)
- **Version Control**: File-based backups (pre-Git ubiquity)
- **Testing**: Manual validation via PDF reports
- **Deployment**: Single-machine execution

---

## Lessons Learned & Future Enhancements

### What Worked Well
✅ Modular architecture separated concerns effectively
✅ Multiple models provided robustness against model-specific failures
✅ Automated reporting saved significant manual effort
✅ Database-centric design enabled historical analysis
✅ Rolling windows adapted to changing market conditions

### Limitations Recognized
❌ **No Formal Backtesting**: Lacked rigorous train/test split methodology
❌ **Missing Risk Management**: No stop-loss, position sizing, or portfolio-level controls
❌ **Transaction Costs Ignored**: Forecasts didn't account for bid-ask spread or commissions
❌ **Single Feature**: Only price history used (no volume, volatility, etc.)
❌ **No Model Selection Logic**: All models run but no systematic way to choose best forecast
❌ **Hardcoded Parameters**: Database credentials and file paths embedded in source
❌ **Limited Error Handling**: Catch blocks print exceptions but don't recover gracefully

### Modern Improvements (Hypothetical)
If rebuilding today, would incorporate:
- **Machine Learning**: LSTM/Transformer models instead of classical statistics
- **Feature Engineering**: Volume, volatility, order book data, sentiment analysis
- **Backtesting Framework**: Walk-forward analysis with out-of-sample validation
- **Risk Management**: Kelly criterion position sizing, stop-losses, drawdown limits
- **Cloud Infrastructure**: Distributed processing, low-latency execution
- **Real-Time Execution**: Direct broker API integration for automated trading
- **Monitoring & Alerting**: Performance dashboards, anomaly detection
- **A/B Testing**: Compare model variants systematically

---

## Technical Skills Demonstrated

### Software Engineering
- Object-oriented design and Java programming
- Database design and SQL optimization
- Third-party library integration
- Complex data pipeline orchestration
- File I/O and resource management
- Exception handling and debugging

### Quantitative Analysis
- Statistical forecasting methodology
- Time-series analysis techniques
- Model parameter optimization
- Signal generation from predictions
- Historical data analysis

### Data Engineering
- Database schema design for time-series data
- ETL processes for market data
- Efficient query optimization
- Data serialization (XML configuration)
- Large-scale batch processing

### Visualization & Communication
- Chart design for financial data
- Multi-page document generation
- Automated report layouts
- Information hierarchy and navigation
- Professional presentation quality

---

## Project Statistics

- **Lines of Code**: ~1,150 (CpCharting: ~605, CpForecasting: ~545)
- **Configuration Files**: 150+ XML files in cpconfig/
- **Dependencies**: 12 JAR files totaling ~13MB
- **Database Tables**: 3 primary tables with complex schemas
- **Forecasting Models**: 5 distinct statistical algorithms
- **Output**: Multi-file PDF reports, 4 charts per page, 100 pages per file
- **Data Granularity**: 15-second intervals with millisecond timestamps
- **Development Timeline**: 2006-2007 (exact timeline unknown)

---

## Conclusion

Cherry Picker represents a significant independent achievement in quantitative finance software development. Built entirely solo during 2006-2007, it demonstrates:

1. **Early Adoption**: Implemented ensemble forecasting and adaptive learning before they became mainstream in finance
2. **Technical Breadth**: Combined database engineering, statistical modeling, and visualization into cohesive system
3. **Production Quality**: Generated actionable outputs suitable for real trading decisions
4. **End-to-End Thinking**: Solved the complete problem from data to decision, not just isolated components

While the specific technologies and algorithms are now dated, the **systematic, data-driven approach** to market analysis remains the foundation of modern quantitative trading. This project showcases the ability to:
- Independently learn and apply complex technical concepts
- Integrate multiple technologies into working systems
- Think quantitatively about financial markets
- Build production-quality software without external support

The codebase serves as a historical artifact demonstrating early retail adoption of algorithmic trading methodologies that have since become industry standard.

---

## Appendix: Technical Details

### Compilation Commands
```bash
# CpCharting
javac -classpath "itext-1.4.3.jar:jfreechart-1.0.1.jar:jcommon-1.0.5.jar:sqljdbc.jar:servlet.jar:." CpCharting.java

# CpForecasting
javac -classpath "OpenForecast-0.4.0.jar:sqljdbc.jar:mssqlserver.jar:msbase.jar:msutil.jar:." CpForecasting.java
```

### Execution Commands
```bash
# Generate charts (output: c:\cpcharts1.pdf, c:\cpcharts2.pdf, ...)
java -classpath "itext-1.4.3.jar;jfreechart-1.0.1.jar;jcommon-1.0.5.jar;sqljdbc.jar;servlet.jar;." CpCharting [output_prefix]

# Run forecasting for date range
java -classpath "OpenForecast-0.4.0.jar;sqljdbc.jar;mssqlserver.jar;msbase.jar;msutil.jar;shiftone-jrat.jar;." CpForecasting <start_date> <end_date>

# Example:
java -classpath "..." CpForecasting "10/25/05" "10/25/05"
```

### Sample Data Format (cp_process_live.csv)
```
Symbol,Date,Entry Time,Entry Price,Exit Time,Exit Price,Return %,Cumulative Return,Various Gain Calculations...
PCYC,01/12/07,09:33:28.0,5.53,09:34:59,5.31333,-0.0391802,...
ASIA,01/12/07,09:34:43.0,8.505,09:40:13,8.65008,0.017058,...
```

### Configuration File Structure (cpeval.xml excerpt)
```xml
<sixx.object sixx.type="CpEvaluation">
    <sixx.object sixx.name="symbol" sixx.type="String">SUPG</sixx.object>
    <sixx.object sixx.name="sdate" sixx.type="String">4/4/06</sixx.object>
    <sixx.object sixx.name="mintime" sixx.type="Timestamp">...</sixx.object>
    <sixx.object sixx.name="maxtime" sixx.type="Timestamp">...</sixx.object>
    <sixx.object sixx.name="skip" sixx.type="True">true</sixx.object>
    <sixx.object sixx.name="minp" sixx.type="Double">5.34d</sixx.object>
    <sixx.object sixx.name="maxp" sixx.type="Double">5.5d</sixx.object>
</sixx.object>
```
