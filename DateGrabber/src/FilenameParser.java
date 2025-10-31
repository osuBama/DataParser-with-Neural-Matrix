import javafx.application.Platform;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class FilenameParser {

    public static void main(String[] args) {
        String inputFile = "C:\\Users\\Osubama\\Downloads\\CACIB-EU_Pending_Report_12-12-2024.csv";
        String outputFile = "C:\\Users\\Osubama\\Downloads\\CACIB-EU_Pending_Report_Parsed.csv";
        String columnName = "";
        String dateRange = "";
        List<String> dataSources = Arrays.asList( // Customize according to customer's filenames
                "BBG_IB_UK",
                "BBG_IB_FR",
                "BBG_MSG_FR",
                "BBG_MSG_UK",
                "FXT_UK",
                "FXT_EMEA_FR",
                "CA_dailychat_report_ca_mapped",
                "parisdaily",
                "londondaily",
                "londondailyntrx",
                "parisdailyntrx",
                "londonondemandntrx",
                "parisondemandntrx",
                "FXT_ASIA",
                "REU_UK",
                "REU_FR",
                "Movius_UK",
                "Movius_FR",
                "SYM_WRLD"
        );


        try {
            List<String[]> inputLines = readCSV(inputFile); // Read the CSV file
            Map<String, Set<String>> dateMap = new HashMap<>();
            List<String> dirtyNames = new ArrayList<>();
            String regex = "(2024(?:-\\d{2}-\\d{2}|\\d{2}\\d{2}\\d{2}))(?:_(2024(?:-\\d{2}-\\d{2}|\\d{2}\\d{2}\\d{2})))?"; // Regex to find the dates in the filenames
            //!!ATTENTION!! - This regex works wonderfully for every single data source EXCEPT CA_dailychat_report_ca_mapped. If you want to fix that, good luck my friend.

            for (String[] line : inputLines) {
                String filename = line[1];  // Only process the "filename" column (index 2)
          

                filename.replace(".zip", ""); // Removes file extensions. Customize according to the present data sources.
                filename.replace(".csv", "");
                System.out.println(filename);
                dirtyNames.add(filename);


            }



            for (String dirtyName : dirtyNames) {           // This section finds and adds the dates to the data structure that is then exported to CSV (dateMap).
                Pattern pattern = Pattern.compile(regex);
                Matcher matcher = pattern.matcher(dirtyName);


                while (matcher.find()) {
                    String date1 = matcher.group(1) != null ? matcher.group(1) : "";
                    String date2 = matcher.group(2) != null ? matcher.group(2) : "";

                    if (!date2.isEmpty()) {
                        dateRange = date1 + " - " + date2;
                    } else {
                        dateRange = date1;
                        System.out.println(date1); //For the love of all that is holy, do not remove this print
                    }

                }
                for (String dataSource : dataSources) {
                    if (dirtyName.contains(dataSource)) {
                        System.out.println(columnName);
                        columnName = dataSource;

                    }
                }

                // If none of the patterns matched, ignore the file
                if (columnName.isEmpty() || dateRange.isEmpty() || columnName.matches("platform") || columnName.matches("description")) {
                    System.out.println("skip");
                    continue;
                }

                // Add date to corresponding column
                dateMap.putIfAbsent(columnName, new HashSet<>());
                dateMap.get(columnName).add(dateRange);
            }

            // Create output file with the parsed data
            writeCSV(outputFile, dateMap, dataSources);
            System.out.println("Processing complete. Output saved to " + outputFile);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Read input CSV file into a list of String arrays, ignoring unnecessary columns
    private static List<String[]> readCSV(String inputFile) throws IOException {
        List<String[]> lines = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(Paths.get(inputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                // Using regex to split by comma while accounting for quoted fields
                String[] columns = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");  // Regex to properly handle quoted commas
                System.out.println(Arrays.toString(columns)); //DO NOT REMOVE THIS SOUT
                lines.add(columns); // Add the line to the list
            }
        }
        return lines;
    }

    // Write output to CSV
    private static void writeCSV(String outputFile, Map<String, Set<String>> dateMap, List<String> dataSources) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(outputFile))) {
            // Write header directly from dataSources
            for (int i = 0; i < dataSources.size(); i++) {
                writer.write(dataSources.get(i));
                if (i < dataSources.size() - 1) {
                    writer.write(","); // Add comma between headers
                }
            }
            writer.newLine();

            // Find the maximum number of dates in any column. God I love streams.
            int maxRows = dateMap.values().stream()
                    .mapToInt(Set::size)
                    .max()
                    .orElse(0);

            // Write data rows - careful with this since there seems to be some concurrency issues but it should be fine.
            for (int i = 0; i < maxRows; i++) {
                for (int j = 0; j < dataSources.size(); j++) {
                    String dataSource = dataSources.get(j);
                    Set<String> dates = dateMap.getOrDefault(dataSource, new HashSet<>());
                    List<String> dateList = new ArrayList<>(dates);
                    writer.write((i < dateList.size() ? dateList.get(i) : ""));
                    if (j < dataSources.size() - 1) {
                        writer.write(","); // Add comma between cells
                    }
                }
                writer.newLine();
            }
        }
    }
}