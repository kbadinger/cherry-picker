import java.sql.*;
import com.lowagie.text.pdf.PdfDestination;
import com.lowagie.text.pdf.PdfOutline;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

import com.lowagie.text.*;
//import com.lowagie.text.pdf.*;
//import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.DefaultFontMapper;
//import com.lowagie.text.pdf.FontMapper;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfTemplate;
import com.lowagie.text.pdf.PdfWriter;

import org.jfree.chart.ChartFactory;
//import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.renderer.xy.StandardXYItemRenderer;
import org.jfree.chart.renderer.xy.XYItemRenderer;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.time.TimeSeries;
import org.jfree.data.time.*;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.Marker;
import org.jfree.chart.title.*;
import java.awt.Color;
//import org.jfree.data.time.TimeSeriesDataItem;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.time.TimeSeriesCollection;
//import org.jfree.ui.ApplicationFrame;

import org.jfree.ui.RectangleAnchor;
import org.jfree.ui.TextAnchor;


/**
 * CpCharting - Automated PDF Chart Generation for Stock Trading Analysis
 *
 * HISTORICAL ARCHIVE (2006-2007)
 * This code is preserved as-is for historical and educational purposes.
 * It demonstrates early retail algorithmic trading systems before they became mainstream.
 *
 * SECURITY WARNING: Contains outdated libraries with known vulnerabilities.
 * NOT suitable for production use without significant modernization.
 *
 * @author Kevin Badinger
 * @version 1.0 (2006-2007)
 */
public class CpCharting extends PdfPageEventHelper {
	public PdfTemplate tpl;

	public String defaultName = "cpcharts";


	public BaseFont helv;

	public PdfPTable table;

	public void onOpenDocument(PdfWriter writer, Document document) {
		try {

			table = new PdfPTable(2);

			// initialization of the template
			tpl = writer.getDirectContent().createTemplate(100, 100);
			tpl.setBoundingBox(new Rectangle(-20, -20, 100, 100));
			// initialization of the font
			helv = BaseFont.createFont("Helvetica", BaseFont.WINANSI, false);
		} catch (Exception e) {
			throw new ExceptionConverter(e);
		}
	}

	public void onEndPage(PdfWriter writer, Document document) {
		PdfContentByte cb = writer.getDirectContent();
		cb.saveState();
		// write the headertable
		table.setTotalWidth(document.right() - document.left());
		table.writeSelectedRows(0, -1, document.left(), document.getPageSize()
				.height() - 50, cb);
		// compose the footer
		String text = "Page " + writer.getPageNumber() + " of ";
		float textSize = helv.getWidthPoint(text, 10);
		float textBase = document.bottom();
		cb.beginText();
		cb.setFontAndSize(helv, 10);

		cb.setTextMatrix(document.left(), textBase);
		cb.showText(text);
		cb.endText();
		cb.addTemplate(tpl, document.left() + textSize, textBase);

		cb.saveState();

	}

	public void onCloseDocument(PdfWriter writer, Document document) {
		tpl.beginText();
		tpl.setFontAndSize(helv, 10);
		tpl.setTextMatrix(0, 0);
		tpl.showText("" + (writer.getPageNumber() - 1));
		tpl.endText();
	}

	public void runme() {

		try {

			DefaultFontMapper mapper = new DefaultFontMapper();
			Millisecond minMillisecond = null;
			Millisecond maxMillisecond = null;
			TimeSeriesCollection dataset = null;

			//set to 1 more then wanted on the page.
			int chartsperpage = 5;

			//275 * 3
			int height = 825 / (chartsperpage - 1);
			int width = 560;
			int currentHeight = (height * (chartsperpage - 2)) + 15;
			int chartnumber = 1;
			int page = 0;
			int doccount = 1;

			String labeldesc = "";

			TimeSeries observations = new TimeSeries("Time", Millisecond.class);

			// ========================================================================
			// HISTORICAL NOTE: Database credentials were hardcoded in original 2006 code
			// For modern implementation, use environment variables or configuration files
			// ========================================================================
			DriverManager
					.registerDriver(new com.microsoft.jdbc.sqlserver.SQLServerDriver());

			// TODO: Replace with secure credential management
			// Original connection string (credentials removed for public archive):
			// jdbc:microsoft:sqlserver://localhost:1433;databasename=cp
			String dbUrl = System.getProperty("DB_URL", "jdbc:microsoft:sqlserver://localhost:1433;databasename=cp");
			String dbUser = System.getProperty("DB_USER", "sa");
			String dbPassword = System.getProperty("DB_PASSWORD", ""); // Credential removed for security

			Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
 

			try {

//				java.sql.PreparedStatement insertForecast;

//				insertForecast = connection
//						.prepareStatement("update c set gain = mgain from foo_maxes m 	join cp_chartvalues c 		on m.symbol = c.symbol 		and m.trandate = c.trandate where c.gain is null");
			//	insertForecast.executeUpdate();
				connection.commit();

			} catch (Exception e) {
				System.out.println(e.toString());
			}

			String searchUserQuery = "select distinct gain, chartgroup, entrydate, min(value_value) as value_value, trandate, symbol, type_key, value_text, ord, maxt, mint, keyord from cp_chartvalues     group by gain, chartgroup, entrydate, trandate, symbol, ord , type_key, value_text,  maxt, mint, keyord   order by      gain, symbol, trandate, type_key, ord,  chartgroup, entrydate  ";
			// cp.type_key = 'maxCleanPrice'

			String dateformat = "";
			
			String filepre = defaultName;
			
			Statement stmt = connection.createStatement();

			java.sql.Timestamp tnew = null;
			java.sql.Timestamp told = null;
			String cnew = null;
			String cold = null;
			String snew = null;
			String sold = null;
			String knew = null;
			String kold = null;

			System.out.println(searchUserQuery);

			Document document = null;

			File fileName = null;

			OutputStream out = null;

			PdfWriter writer = null;

			document = new Document(PageSize.A4, 50, 5, 5, 5);

			// HISTORICAL NOTE: Original code used hardcoded Windows path (c:\)
			// For modern implementation, use configurable output directory
			String outputDir = System.getProperty("OUTPUT_DIR", "c:\\");
			fileName = new File(outputDir + filepre + Integer.toString(doccount) + ".pdf");

			out = new BufferedOutputStream(new FileOutputStream(fileName));

			writer = PdfWriter.getInstance(document, out);
			writer.setPageEvent(new CpCharting());

			// PdfWriter writer = PdfWriter.getInstance(document, out);
			document.addAuthor("Kevin Badinger");
			document.addSubject("CP");

			document.open();

			/*
			 * Font footerFont = FontFactory.getFont(FontFactory.HELVETICA,
			 * 8.0F, Font.NORMAL); HeaderFooter footer = new HeaderFooter(new
			 * Phrase("Page ", footerFont), true);
			 * footer.setBorder(HeaderFooter.NO_BORDER);
			 * footer.setAlignment(HeaderFooter.ALIGN_CENTER);
			 * document.setPageCount(1); document.setFooter(footer);
			 */

			ResultSet rs = stmt.executeQuery(searchUserQuery);

			int newchart = 0;

			while (rs.next()) {
//ctr = ctr + 1;
//System.out.println(Integer.toString(ctr));
//if (ctr == 2170)
//{
//	System.out.println("test");
//
//}
				if (tnew == null) {
					
					tnew = rs.getTimestamp("trandate");
					told = rs.getTimestamp("trandate");
					snew = rs.getString("symbol");
					sold = rs.getString("symbol");
					knew = rs.getString("type_key");
					kold = rs.getString("type_key");
					labeldesc = rs.getString("value_text") + " (" + Float.toString(rs.getFloat("gain")) + ") ";
					cnew = rs.getString("chartgroup");
					cold = rs.getString("chartgroup");
				}
				  dateformat = java.text.DateFormat.getDateInstance(
						java.text.DateFormat.SHORT).format(
						(java.util.Date) told);
				// 2/16/02

				tnew = rs.getTimestamp("trandate");
				snew = rs.getString("symbol");
				knew = rs.getString("type_key");
				cnew = rs.getString("chartgroup");

				
if ((sold.equals(snew) == false)
						|| (kold.equals(knew) == false)
						|| (tnew.equals(told) == false)) {

					if (cnew.equals("N") || cold.equals("N")
							|| cnew.equals(cold) == false) {

						if (cold.equals("N")) {
							dataset = new TimeSeriesCollection();
						}

						dataset.addSeries(observations);
						dataset.setDomainIsPointsInTime(true);

						// XYPlot plot = chart.getXYPlot();
						// plot.setBackgroundPaint(Color.lightGray);
						// plot.setDomainGridlinePaint(Color.white);
						// plot.setRangeGridlinePaint(Color.white);
						// plot.setAxisOffset(new Spacer(Spacer.ABSOLUTE, 4, 4,
						// 4, 4));
						// ValueAxis axis = plot.getDomainAxis();
						// axis.setAutoRange(true);
						// axis.setFixedAutoRange(60000.0); // 60 seconds
						//
						// plot.setDataset(1, dataset2);
						// NumberAxis rangeAxis2 = new NumberAxis("Range Axis
						// 2");
						// rangeAxis2.setAutoRangeIncludesZero(false);
						// plot.setRenderer(1, new DefaultXYItemRenderer());
						// plot.setRangeAxis(1, rangeAxis2);
						// plot.mapDatasetToRangeAxis(1, 1);

						JFreeChart chart = ChartFactory.createTimeSeriesChart(
								sold + "(" + dateformat + ") " + labeldesc ,
								"Time", "Value", (XYDataset) dataset, false, // Legend
								true, // Tooltips
								false);// URLs

						TextTitle title = new TextTitle(sold + "(" + dateformat
								+ ") " + labeldesc );

						title.setFont(new java.awt.Font("SansSerif",
								java.awt.Font.PLAIN, 10));

						chart.setTitle(title);

						XYPlot plot = chart.getXYPlot();
						XYItemRenderer renderer = plot.getRenderer();
						if (renderer instanceof StandardXYItemRenderer) {
							StandardXYItemRenderer r = (StandardXYItemRenderer) renderer;
							r.setPlotShapes(false);
							r.setDefaultShapesFilled(Boolean.TRUE);
						}
//chart.setBorderVisible(false);

						double millis = 0;

						if (minMillisecond != null) {
							millis = minMillisecond.getFirstMillisecond();
							Marker minEnd = new ValueMarker(millis);
							minEnd.setPaint(Color.RED);
							minEnd.setLabel("Max");
							minEnd.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
							minEnd.setLabelTextAnchor(TextAnchor.TOP_RIGHT);
							plot.addDomainMarker(minEnd);
						}

						if (maxMillisecond != null) {
							millis = maxMillisecond.getFirstMillisecond();
							Marker maxEnd = new ValueMarker(millis);
							maxEnd.setPaint(Color.GREEN);
							maxEnd.setLabel("Min");
							maxEnd.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
							maxEnd.setLabelTextAnchor(TextAnchor.TOP_RIGHT);
							plot.addDomainMarker(maxEnd);
						}
						
						if (chartnumber == chartsperpage ) { //||  newchart == 1) {

							if (page == 100) {

								document.close();

								out.close();
								page = 0;
								doccount = doccount + 1;

								document = new Document(PageSize.A4, 50, 5, 5, 5);
								
								fileName = new File(outputDir + filepre
										+ Integer.toString(doccount) + ".pdf");

								out = new BufferedOutputStream(
										new FileOutputStream(fileName));

								writer = PdfWriter.getInstance(document, out);
								writer.setPageEvent(new CpCharting());

								document.addAuthor("Kevin Badinger");
								document.addSubject("CP");

								document.open();

								currentHeight = (height * (chartsperpage - 2)) + 15;
								chartnumber = 1;

							} else {
								currentHeight = (height * (chartsperpage - 2)) + 15;
								chartnumber = 1;

								document.newPage();
								page = page + 1;

							}

						}


						if ((sold.equals(snew) == false))
								{
							 PdfContentByte cb = writer.getDirectContent();
						        PdfDestination destination = new PdfDestination(PdfDestination.FITH, 1);
						        PdfOutline outline = new PdfOutline(cb.getRootOutline(), destination, snew + "-" + knew );
								
								}
						PdfContentByte cb = writer.getDirectContent();

						PdfTemplate tp = cb.createTemplate(width, height);

						Graphics2D g2 = tp
								.createGraphics(width, height, mapper);

						Rectangle2D r2D = new Rectangle2D.Double(0, 0, width,
								height);

						chart.draw(g2, r2D);

						g2.dispose();

						cb.addTemplate(tp, 25, currentHeight);

						currentHeight = currentHeight - height;
						chartnumber = chartnumber + 1;

						observations.clear();
						
						newchart = 0;
						
						if (sold.equals(snew) == false)
						{newchart = 1;}

						
						tnew = rs.getTimestamp("trandate");
						told = rs.getTimestamp("trandate");
						snew = rs.getString("symbol");
						sold = rs.getString("symbol");
						cold = rs.getString("chartgroup");
						cnew = rs.getString("chartgroup");
						knew = rs.getString("type_key");
						kold = rs.getString("type_key");
						labeldesc = rs.getString("value_text") + " (" + Float.toString(rs.getFloat("gain")) + ") ";
						
						observations = new TimeSeries(knew, Millisecond.class);
					} else {

						if ((cnew.equals(cold))) {
							dataset = new TimeSeriesCollection();
							dataset.addSeries(observations);
						} else {

							dataset.addSeries(observations);
						}

						// observations.clear();

						tnew = rs.getTimestamp("trandate");
						told = rs.getTimestamp("trandate");
						snew = rs.getString("symbol");
						sold = rs.getString("symbol");
						cold = rs.getString("chartgroup");
						cnew = rs.getString("chartgroup");
						knew = rs.getString("type_key");
						kold = rs.getString("type_key");
						labeldesc = rs.getString("value_text");
						observations = new TimeSeries(knew, Millisecond.class);

					}
				}

				if (rs.getString("maxt").equals("X")) {
					minMillisecond = new Millisecond(rs
							.getTimestamp("entrydate"));
				}
				if (rs.getString("mint").equals("M")) {
					maxMillisecond = new Millisecond(rs
							.getTimestamp("entrydate"));
				}
				observations.add(new Millisecond(rs.getTimestamp("entrydate")),
						rs.getFloat("value_value"));

			}

			
			
			
			
			
			
			if (cold.equals("N")) {
				dataset = new TimeSeriesCollection();
			}

			dataset.addSeries(observations);
			dataset.setDomainIsPointsInTime(true);


			JFreeChart chart = ChartFactory.createTimeSeriesChart(
					sold + "(" + dateformat + ") " + labeldesc ,
					"Time", "Value", (XYDataset) dataset, false, // Legend
					true, // Tooltips
					false);// URLs

			TextTitle title = new TextTitle(sold + "(" + dateformat
					+ ") " + labeldesc );

			title.setFont(new java.awt.Font("SansSerif",
					java.awt.Font.PLAIN, 10));

			chart.setTitle(title);

			XYPlot plot = chart.getXYPlot();
			XYItemRenderer renderer = plot.getRenderer();
			if (renderer instanceof StandardXYItemRenderer) {
				StandardXYItemRenderer r = (StandardXYItemRenderer) renderer;
				r.setPlotShapes(false);
				r.setDefaultShapesFilled(Boolean.TRUE);
			}
//chart.setBorderVisible(false);

			double millis = 0;

			if (minMillisecond != null) {
				millis = minMillisecond.getFirstMillisecond();
				Marker minEnd = new ValueMarker(millis);
				minEnd.setPaint(Color.RED);
				minEnd.setLabel("Max");
				minEnd.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
				minEnd.setLabelTextAnchor(TextAnchor.TOP_RIGHT);
				plot.addDomainMarker(minEnd);
			}

			if (maxMillisecond != null) {
				millis = maxMillisecond.getFirstMillisecond();
				Marker maxEnd = new ValueMarker(millis);
				maxEnd.setPaint(Color.GREEN);
				maxEnd.setLabel("Min");
				maxEnd.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
				maxEnd.setLabelTextAnchor(TextAnchor.TOP_RIGHT);
				plot.addDomainMarker(maxEnd);
			}
			


			
			
			if (cold.equals("N")) {
				dataset = new TimeSeriesCollection();
			}

			dataset.addSeries(observations);
			dataset.setDomainIsPointsInTime(true);

			
			  chart = ChartFactory.createTimeSeriesChart(
					sold + "(" + dateformat + ") " + labeldesc ,
					"Time", "Value", (XYDataset) dataset, false, // Legend
					true, // Tooltips
					false);// URLs

			  title = new TextTitle(sold + "(" + dateformat
					+ ") " + labeldesc );

			title.setFont(new java.awt.Font("SansSerif",
					java.awt.Font.PLAIN, 10));

			chart.setTitle(title);

			  plot = chart.getXYPlot();
			  renderer = plot.getRenderer();
			if (renderer instanceof StandardXYItemRenderer) {
				StandardXYItemRenderer r = (StandardXYItemRenderer) renderer;
				r.setPlotShapes(false);
				r.setDefaultShapesFilled(Boolean.TRUE);
			}
//chart.setBorderVisible(false);

			  millis = 0;

			if (minMillisecond != null) {
				millis = minMillisecond.getFirstMillisecond();
				Marker minEnd = new ValueMarker(millis);
				minEnd.setPaint(Color.RED);
				minEnd.setLabel("Max");
				minEnd.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
				minEnd.setLabelTextAnchor(TextAnchor.TOP_RIGHT);
				plot.addDomainMarker(minEnd);
			}

			if (maxMillisecond != null) {
				millis = maxMillisecond.getFirstMillisecond();
				Marker maxEnd = new ValueMarker(millis);
				maxEnd.setPaint(Color.GREEN);
				maxEnd.setLabel("Min");
				maxEnd.setLabelAnchor(RectangleAnchor.TOP_RIGHT);
				maxEnd.setLabelTextAnchor(TextAnchor.TOP_RIGHT);
				plot.addDomainMarker(maxEnd);
			}
			
			
			PdfContentByte cb = writer.getDirectContent();
			
			PdfTemplate tp = cb.createTemplate(width, height);

			Graphics2D g2 = tp
					.createGraphics(width, height, mapper);

			Rectangle2D r2D = new Rectangle2D.Double(0, 0, width,
					height);

			chart.draw(g2, r2D);

			g2.dispose();

			cb.addTemplate(tp, 25, currentHeight);
			
			
			
			
			
			
			
			document.close();

			out.close();

		} catch (Exception e) {
			System.out.println(e.toString());

		}

//		 try {
//		 Runtime.getRuntime().exec("c:\\acro\\Reader\\AcroRd32.exe\" /t c:\\cp1.pdf \"ESP\"");
//		 }
//		 catch (Exception e)
//		 {
//		 System.out.println(e.toString());
//		 }

	}

	public static void main(String[] args) {
		CpCharting cp = new CpCharting();
		
		 cp.defaultName = "cpcharts";

		
		if (args.length > 0)
		    cp.defaultName = args[0];

		
		cp.runme();
	}

}