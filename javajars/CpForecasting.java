import java.io.*;
//import java.net.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.*;

//import net.sourceforge.openforecast.*;
import net.sourceforge.openforecast.models.*;
import net.sourceforge.openforecast.ForecastingModel;
import net.sourceforge.openforecast.DataSet;
import net.sourceforge.openforecast.DataPoint;
import net.sourceforge.openforecast.Observation;
//import net.sourceforge.openforecast.Forecaster;

/**
 * CpForecasting - Multi-Model Statistical Forecasting Engine for Stock Trading
 *
 * HISTORICAL ARCHIVE (2006-2007)
 * This code is preserved as-is for historical and educational purposes.
 * It demonstrates ensemble forecasting methods applied to intraday stock data
 * before such approaches became mainstream in quantitative finance.
 *
 * Implements multiple forecasting models:
 * - Simple Exponential Smoothing (SES)
 * - Double Exponential Smoothing (DES)
 * - Moving Average Models (MAM)
 * - Weighted Moving Averages (WMA)
 * - Polynomial Regression (BRR)
 *
 * SECURITY WARNING: Contains outdated libraries and hardcoded credentials.
 * NOT suitable for production use without significant modernization.
 *
 * @author Kevin Badinger
 * @version 1.0 (2006-2007)
 */
public class CpForecasting {

	public DataSet observedData;

	// public int ctr = 0;

	// private long fStart;

	// private long fStop;

	public float initvalue = 0;

	public int minvalues = 10;
    BufferedWriter out;
    
	public double[] defaultWeights = { 0.1, 0.0947368, 0.0894737, 0.0842105,
			0.0789474, 0.0736842, 0.0684211, 0.0631579, 0.0578947, 0.0526316,
			0.0473684, 0.0421053, 0.0368421, 0.0315789, 0.0263158, 0.0210526,
			0.0157895, 0.0105263, 0.00526316 };

	public double[] default50Weights = { 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0286, 0.0286, 0.0286, 0.0286, 0.0286, 0.0245, 0.0245, 0.0245, 0.0245, 0.0245, 0.0245, 0.0245, 0.0245, 0.0245, 0.0245, 0.0204, 0.0204, 0.0204, 0.0204, 0.0204, 0.0204, 0.0204, 0.0204, 0.0204, 0.0204, 0.0163, 0.0163, 0.0163, 0.0163, 0.0163, 0.0163, 0.0163, 0.0163, 0.0163, 0.0163, 0.0122, 0.0122, 0.0122, 0.0122, 0.0122, 0.0122, 0.0122, 0.0122, 0.0122, 0.0122, 0.0082, 0.0082, 0.0082, 0.0082, 0.0082, 0.0082, 0.0082, 0.0082, 0.0082, 0.0082, 0.0041, 0.0041, 0.0041, 0.0041, 0.0041, 0.0041, 0.0041, 0.0041, 0.0041, 0.0041};

	public double[] default10Weights = {0.1754, 0.1754, 0.1754, 0.0877, 0.0877, 0.0877, 0.0526, 0.0526, 0.0526, 0.0526 };

	public double[] default5Weights = { 0.0667, 0.1333, 0.2, 0.2667, 0.3333 };

	public double[] default15Weights = { 0.0083, 0.0167, 0.025, 0.0333, 0.0417,
			0.05, 0.0583, 0.0667, 0.075, 0.0833, 0.0917, 0.1, 0.1083, 0.1167,
			0.125 };

	java.sql.PreparedStatement insertForecast;

	public static double round(double val, int places) {
		long factor = (long) Math.pow(10, places);

		val = val * factor;
		long tmp = Math.round(val);
		return (double) tmp / factor;
	}

	public static float round(float val, int places) {
		long factor = (long) Math.pow(10, places);

		val = val * factor;
		long tmp = Math.round(val);
		return (float) tmp / factor;
	}

	public void addToDatabase(float val, String snew, java.sql.Timestamp edate,
			String eKey, String eDesc, java.sql.Timestamp tnew,
			Connection connection, String bfm, String group) {
		try {
			// if (insertForecast == null) {
			insertForecast = connection
					.prepareStatement("insert into cp_processed_results_st (symbol, entrydate, trandate, value_text, value_value, type_key, bestfitmodel, ord, chartgroup) values (?, ?, ?,?,  ?, ?, ?, 50, ?)");
			// }

			insertForecast.setTimestamp(2, edate);
			insertForecast.setTimestamp(3, tnew);
			insertForecast.setString(1, snew);
			insertForecast.setString(4, eDesc);
			insertForecast.setString(6, eKey);
			insertForecast.setString(7, bfm);

			insertForecast.setString(8, group);

			insertForecast.setFloat(5, round(val, 4));

			insertForecast.executeUpdate();
			connection.commit();

		} catch (Exception e) {
			System.out.println(e.toString());

		}

//		   try {
// 
//
//			   out.write(snew.toString() + "," + edate.toString() + "," + tnew.toString() + ","+ eDesc.toString() + "," + round(val,4)+ "," + eKey.toString() + ","+bfm.toString() +",50,"+group.toString()+"\n");
//
//		    } catch (IOException e) {
//		    }
		    }

	public void runForecasts(String modeltype, String desclabel,
			int periodstouse, String group, String d1, String d2) {

		// try {


		   try {
		         out = new BufferedWriter(new FileWriter(  modeltype +   "aForecast.txt"));
		      
		    } catch (IOException e) {
		    }
		
		Calendar cal = Calendar.getInstance(TimeZone.getDefault());
		int fullctr = 1;
		Queue dpq = null;
		String DATE_FORMAT = "yyyy-MM-dd HH:mm:ss";
		java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat(
				DATE_FORMAT);
		sdf.setTimeZone(TimeZone.getDefault());

		System.out.println("Starting " + modeltype + " : "
				+ sdf.format(cal.getTime()));
		Connection connection = null;
		Statement stmt = null;
		String  searchUserQuery = "select entrydate, value_value, symbol, trandate, "+
		"timeposition from cp_processed_results where type_key = 'maxCleanPrice' and "+
		"trandate >=  convert( datetime, '" + d1 + "') and trandate <= convert( datetime, '" + d2 + "')  "+
		" order by symbol, trandate, entrydate";
		
		try {
			// ========================================================================
			// HISTORICAL NOTE: Database credentials were hardcoded in original 2006 code
			// For modern implementation, use environment variables or configuration files
			// ========================================================================
			DriverManager
					.registerDriver(new com.microsoft.jdbc.sqlserver.SQLServerDriver());

			// TODO: Replace with secure credential management
			// Original connection string (credentials removed for public archive):
			// jdbc:microsoft:sqlserver://kbad_lp2:1433;databasename=cherrypicker
			String dbUrl = System.getProperty("DB_URL", "jdbc:microsoft:sqlserver://localhost:1433;databasename=cherrypicker");
			String dbUser = System.getProperty("DB_USER", "sa");
			String dbPassword = System.getProperty("DB_PASSWORD", ""); // Credential removed for security

			connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
//		
//		      Class.forName("org.relique.jdbc.csv.CsvDriver");
//
//		      connection = DriverManager.getConnection("jdbc:relique:csv:c:\\" );

//		      Class.forName("jstels.jdbc.csv.CsvDriver");
		      
		      // create a connection. The first command line parameter is assumed to
		      //  be the directory in which the .csv files are held
//		      jstels.jdbc.csv.CsvDriverProperties  csvProps = new jstels.jdbc.csv.CsvDriverProperties();
		      
//		      csvProps.setSeparator("|");             // separator is a bar
		 //     csvProps.setSuppressHeaders(false);     // column headers are on the first line
//		      csvProps.setFileExtension(".txt");      // file extension is .txt

	//	      connection   = DriverManager.getConnection("jdbc:jstels:csv:c:\\" , csvProps);
		 


			
			stmt = connection.createStatement();
		} catch (Exception e) {
			System.out.println("Error with DB" + e.toString());
		}
		java.sql.Timestamp tnew = null;
		java.sql.Timestamp edate = null;
		java.sql.Timestamp told = null;
	
		String snew = null;
		ResultSet rs = null;
		String sold = null;
		try {
			 rs = stmt.executeQuery(searchUserQuery);
		} catch (Exception e) {
			System.out.println("Error with Query" + e.toString());
		}
		int ctr = 1;

		DataSet observedData = new DataSet();
		DataSet requiredDataPoints = new DataSet();

		float fanswer = 0;
		float newvalue = 0;
		if (modeltype.equals("ses")) {
			minvalues = 20;
		} else {
			minvalues = 25;
		}

		 ForecastingModel model = null;
		 try {
			while (rs.next()) {

				// fStart = System.currentTimeMillis();
				// fStop = 0;

				if (tnew == null) {
					tnew = rs.getTimestamp(4);
					told = rs.getTimestamp(4);
					snew = rs.getString(3);
					sold = rs.getString(3);

				}

				edate = rs.getTimestamp(1);
				tnew = rs.getTimestamp(4);
				snew = rs.getString(3);

				if ((sold.equals(snew) == false)
						|| (tnew.equals(told) == false)) {
					observedData = new DataSet();
					ctr = 1;
					fullctr = 1;
					tnew = rs.getTimestamp(4);
					told = rs.getTimestamp(4);
					snew = rs.getString(3);
					sold = rs.getString(3);

				}

				float f = rs.getFloat(2);
				// float tp = rs.getFloat(5);

				

				if (dpq == null)
				{
				dpq = new Queue();
				}
				
				
				DataPoint dp = new Observation(f);
				dp.setIndependentValue("t", ctr);
				// dp.setIndependentValue("t", (double)tp);

				// System.out.println(snew + " " + edate.toString() + " " +
				// Float.toString(f));

				if (modeltype.equals("brr")) {
					dp.setIndependentValue("x2", (Math.random() - 0.5) * 100);
				}

				 if (modeltype.equals("des") || modeltype.equals("mam")) {
					  
						if (dpq.size() == 10)
						{
							dpq.enQueue(dp);
							observedData.add(dpq.deQueue());
							ctr = 0;
							
							Iterator it = observedData.iterator();

								while (it.hasNext()) {
							ctr = ctr + 1;
							
									Observation dpf = (Observation) it.next();
									dpf.setIndependentValue("t", ctr);

								}


						}
						else
						{
							dpq.enQueue(dp);
							observedData.add(dp);
							
						}
							  }
				 else
				 {
				observedData.add(dp);
				 }
				 
				 ctr = ctr + 1;
				
				if (ctr > (periodstouse + 5)) {

					DataPoint rdp = (DataPoint) observedData.toArray()[0];

					try {
						observedData.remove(rdp);

						
						
						ctr = 0;
						
						Iterator it = observedData.iterator();

							while (it.hasNext()) {
						ctr = ctr + 1;
						
								Observation dpf = (Observation) it.next();
								dpf.setIndependentValue("t", ctr);

							}

						
						
						
						
						
						
						
					} catch (Exception e) {
						// System.out.println("Error removing");
					}

				}

//				ctr = ctr + 1;
				fullctr = fullctr + 1;

				

				dp = new Observation(0.0);
/*requiredDataPoints.clear();
				//dp.setIndependentValue("t", fullctr + 10);
				dp.setIndependentValue("t", ctr + 10);

				if (modeltype.equals("brr")) {
					dp.setIndependentValue("x2",
							(Math.random() - 0.5) * 100);
				}

				requiredDataPoints.add(dp);
*/
				
				
				
				float initvalue = 0;
				// if (ctr > 10) {
				// && (fullctr % 2) == 0
				if (ctr > periodstouse) {
					requiredDataPoints.clear();

					// DataSet observedDataCopy = new DataSet(observedData);

					// flfa is the amount to forecast ahead, these are the
					// periods (15 seconds) 4 per minute

					int flfa = 5;

				//	long fcst = System.currentTimeMillis();

					/*
					 * for (int count = fullctr ; count < fullctr + flfa;
					 * count++) { 
					 */
					  dp = new Observation(0.0);
					  dp.setIndependentValue("t", ctr + 5);
					  
					  if (modeltype.equals("brr")) {
					  dp.setIndependentValue("x2", (Math.random() - 0.5) *
					  100); }
					  
					  requiredDataPoints.add(dp); 
					 /* }
					 */

					try {
						if (modeltype.equals("ses")) {
							// long fcst = System.currentTimeMillis();
							// if (model == null || (ctr % 100 == 0)) {
							// model = SimpleExponentialSmoothingModel
							// .getBestFitModel(observedData);
							// } else {
							// model.init(observedData);
							// }
							// System.out.println("fcsttime=" +
							// Long.toString(System.currentTimeMillis() - fcst)
							// +
							// "\n");

							// long fcst = System.currentTimeMillis();
							//		
							 model =
							 SimpleExponentialSmoothingModel.getBestFitModel(observedData);
							//	
							model.init(observedData);

							model.forecast(requiredDataPoints);
							//	
							// System.out.println("fcsttime=" +
							// Long.toString(System.currentTimeMillis() - fcst)
							// +
							// "\n");

						}
						if (modeltype.equals("des") || modeltype.equals("ddm")) {
						 
							model = DoubleExponentialSmoothingModel.getBestFitModel(observedData);
						 
							model.init(observedData);
							model.forecast(requiredDataPoints);
						//	 System.out.println("fcsttime=" + Long.toString(System.currentTimeMillis() - fcst));
							 
						}

						if (modeltype.equals("mam") || modeltype.equals("mas")) {
							
							 int periods = periodstouse;

							 model = new MovingAverageModel(periods);

							model.init(observedData);
							model.forecast(requiredDataPoints);
						}

						if (modeltype.equals("brr")) {

							 model = new PolynomialRegressionModel("t", 5);
							model.init(observedData);
							model.forecast(requiredDataPoints);
						}

						if (modeltype.equals("wsa")) {
							double[] ar = default10Weights;
							 model = new WeightedMovingAverageModel(ar);

							model.init(observedData);
							model.forecast(requiredDataPoints);
						}
						if (modeltype.equals("wma")) {
							 double[] ar = default50Weights;
							 model = new WeightedMovingAverageModel(ar);

							model.init(observedData);
							model.forecast(requiredDataPoints);
						}
						fanswer = 0;
						newvalue = 0;

						// long fcst = System.currentTimeMillis();

						Iterator it = requiredDataPoints.iterator();
						try {
							while (it.hasNext()) {
								DataPoint dpf = (DataPoint) it.next();
								// int index = (int)
								// dpf.getIndependentValue("x");
								// int index =
								// (int)dpf.getIndependentValue("t");
								newvalue = (float) dpf.getDependentValue();

								if (Float.compare(newvalue, 0) == 1) {

									if (initvalue == 0) {
										initvalue = f;
									}

									fanswer = fanswer + (newvalue - initvalue);
									initvalue = newvalue;
								} else {
									System.out.println("Got a 0");

								}

							}
						} catch (Exception e) {
							// System.out.println("Error Forecasting");
						}
					} catch (Exception e) {
						System.out.println("Model Error " + e.toString());
					}

					/*
					 * ForecastingModel bfmforecaster = Forecaster
					 * .getBestForecast(observedData); String bfm =
					 * bfmforecaster.getForecastType();
					 */
					// System.out.println("fcsttime=" +
					// Long.toString(System.currentTimeMillis() - fcst) + "\n");

					// newvalue is the value to enter into the sql database as
					// the forecast
					if (modeltype.equals("wma") || modeltype.equals("wsa")) {
						fanswer = newvalue;
					}

					if (modeltype.equals("des") || modeltype.equals("ddm")) {
						fanswer = newvalue;
					}

					fanswer = newvalue;
					
					addToDatabase(fanswer, snew, edate, modeltype + "Forecast",
							desclabel, tnew, connection, "", group);

				} else {
				//	addToDatabase(fanswer, snew, edate, modeltype + "Forecast",
				//			desclabel, tnew, connection, " ", group);
				}

				// fStop = System.currentTimeMillis();

				// System.out.println("Ctr (time ms)= " + Integer.toString(ctr)
				// + "(" + Long.toString(fStop - fStart) + ")");

			}
		} catch (Exception e) {
		 System.out.println("Error while: " + e.toString());
		}

		

		   try {
		    
    out.close();
		    } catch (IOException e) {
		    }
		    
		System.out.println("Ending " + modeltype + " ctr : "
				+ Integer.toString(ctr) + " Time : "
				+ sdf.format(cal.getTime()));

		/*
		 * } catch (Exception e) { System.out.println(e.toString()); }
		 */
	}

	public static void main(String[] args) {
		CpForecasting fc = new CpForecasting();

		// general format, read entry, when up to 10, start forecasting types

		// fc.runForecasts("ses", "Simple Exponential Model Forecasting", 50,
		// "N");
//		fc.runForecasts("des", "Double Exponential Model Forecasting", 100, "A");
		

		
		
		fc.runForecasts("wma", "Weighted Avg with Divergence/Convergence Forecasting",
			100, "B", args[0], args[1]);
//		fc.runForecasts("wsa", "Weighted Avg with Divergence/Convergence Forecasting", 25, "B");
//		fc.runForecasts("mam", "Moving Avg with Divergence/Convergence Modeling Forecasting", 150, "C");
//		fc.runForecasts("mas", "Moving Avg with Divergence/Convergence Modeling Forecasting", 10, "C");
//		fc.runForecasts("brr", "Binomial Regression Modeling Forecasting", 200,
//				"N");
//		fc.runForecasts("ddm", "Multiple Moving Model using DES", 15, "A");

		
	
//		CpCharting cp = new CpCharting();
//			cp.runme();
			
	}

}