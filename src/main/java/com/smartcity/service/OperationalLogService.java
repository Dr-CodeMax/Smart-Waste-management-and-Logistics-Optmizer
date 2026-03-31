package com.smartcity.service;

import com.smartcity.model.Bin;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

@Service
public class OperationalLogService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String LOG_FOLDER = "logs"; // dedicated folder

    // ================= CSV LOGGING =================
    public void logBinCollection(Bin bin, double distanceKm, double fuelUsed, double totalFuel, String truckId) {

        try {
            File folder = new File(LOG_FOLDER);
            if (!folder.exists()) folder.mkdirs(); // create folder if missing

            String fileName = LOG_FOLDER + "/collection_logs_" + LocalDateTime.now().format(DATE_FORMAT) + ".csv";
            File file = new File(fileName);

            try (FileWriter fw = new FileWriter(file, true);
                 PrintWriter pw = new PrintWriter(fw)) {

                // Write header if new file
                if (file.length() == 0) {
                    pw.println("Timestamp,BinID,Location,FillBefore,FillAfter,Battery%,DistanceKm,FuelUsedL,TotalFuelL,TruckID");
                }

                String line = String.format("%s,%d,%s,%d,%d,%d,%.2f,%.2f,%.2f,%s",
                        LocalDateTime.now().format(TIMESTAMP_FORMAT),
                        bin.getId(),
                        bin.getLocation(),
                        bin.getFillLevel(),
                        0,
                        bin.getBatteryPercentage(),
                        distanceKm,
                        fuelUsed,
                        totalFuel,
                        truckId
                );

                pw.println(line);
            }

            System.out.println("✅ CSV logged: " + file.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ================= GET TODAY'S CSV PATH =================
    public String getTodayLogFilePath() {
        File folder = new File(LOG_FOLDER);
        if (!folder.exists()) folder.mkdirs();
        return LOG_FOLDER + "/collection_logs_" + LocalDateTime.now().format(DATE_FORMAT) + ".csv";
    }

    // ================= CSV → PDF =================
    public File convertCsvToPdf(File csvFile) throws Exception {

        if (!csvFile.exists()) throw new FileNotFoundException("CSV file not found: " + csvFile.getAbsolutePath());

        String pdfPath = csvFile.getAbsolutePath().replace(".csv", ".pdf");
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(pdfPath));
        document.open();

        BufferedReader br = new BufferedReader(new FileReader(csvFile));
        String line;
        PdfPTable table = null;

        while ((line = br.readLine()) != null) {
            String[] cols = line.split(",");
            if (table == null) {
                table = new PdfPTable(cols.length);
                table.setWidthPercentage(100);
            }
            for (String col : cols) {
                PdfPCell cell = new PdfPCell(new Phrase(col));
                cell.setPadding(4);
                table.addCell(cell);
            }
        }

        br.close();
        if (table != null) document.add(table);
        document.close();

        System.out.println("✅ PDF generated: " + pdfPath);
        return new File(pdfPath);
    }

    @Component
public class StartupCsvCreator implements CommandLineRunner {

    private final OperationalLogService logService;

    public StartupCsvCreator(OperationalLogService logService) {
        this.logService = logService;
    }

    @Override
    public void run(String... args) throws Exception {
        File f = new File(logService.getTodayLogFilePath());
        if (!f.exists()) {
            try (FileWriter fw = new FileWriter(f, true);
                 PrintWriter pw = new PrintWriter(fw)) {
                pw.println("Timestamp,BinID,Location,FillBefore,FillAfter,Battery%,DistanceKm,FuelUsedL,TotalFuelL,TruckID");
            }
        }
        System.out.println("✅ Today's CSV ready at: " + f.getAbsolutePath());
    }
}
}