import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FilenameParserUS {
    public static void main(String[] args) {
            String inputFile = "C:\\Users\\Osubama\\Downloads\\CACIB-US_Pending_Report_12-12-2024.csv";
            String outputFile = "C:\\Users\\Osubama\\Downloads\\CACIB-US_Pending_Report_Parsed.csv";
            String columnName = "";
            String dateRange = "";
            List<String> dataSources = Arrays.asList(
                    "BBG_IB_US",
                    "BBG_MSG_US",
                    "CA_dailychat_report_ca_mapped",
                    "usdailyntrx",
                    "SYM_WRLD"
            );


        int BBG_IB_US_count = 0;
        int BBG_MSG_US_count = 0;
        int CA_dailychat_report_ca_mapped_count = 0;
        int usdailyntrx_count = 0;
        int SYM_WRLD_count = 0;

            try {
                List<String[]> inputLines = readCSV(inputFile); // Read the CSV file properly
                Map<String, Set<String>> dateMap = new HashMap<>();
                List<String> dirtyNames = new ArrayList<>();
                String regex = "(2024(?:-\\d{2}-\\d{2}|\\d{2}\\d{2}\\d{2}))(?:_(2024(?:-\\d{2}-\\d{2}|\\d{2}\\d{2}\\d{2})))?";
                // Process each line from input
                for (String[] line : inputLines) {
                    String filename = line[2];  // Only process the "filename" column (index 2)
                    if (filename.contains("BBG_IB_US")) {
                        BBG_IB_US_count++;
                    }
                    if (filename.contains("BBG_MSG_US")) {
                        BBG_MSG_US_count++;
                    }
                    if (filename.contains("CA_dailychat_report_ca_mapped")) {
                        CA_dailychat_report_ca_mapped_count++;
                    }
                    if (filename.contains("usdailyntrx")) {
                        usdailyntrx_count++;
                    }
                    if (filename.contains("SYM_WRLD")) {
                        SYM_WRLD_count++;
                    }

                    filename.replace(".zip", "");
                    filename.replace(".csv", "");
                    dirtyNames.add(filename);

                }
                System.out.println("BBG_IB_US_count: " + BBG_IB_US_count);
                System.out.println("BBG_MSG_US_count: " + BBG_MSG_US_count);
                System.out.println("CA_dailychat_report_ca_mapped_count: " + CA_dailychat_report_ca_mapped_count);
                System.out.println("usdailyntrx_count: " + usdailyntrx_count);
                System.out.println("SYM_WRLD_count: " + SYM_WRLD_count);


                for (String dirtyName : dirtyNames) {
                    Pattern pattern = Pattern.compile(regex);
                    Matcher matcher = pattern.matcher(dirtyName);

                    while (matcher.find()) {
                        String date1 = matcher.group(1) != null ? matcher.group(1) : "";
                        String date2 = matcher.group(2) != null ? matcher.group(2) : "";

                        if (!date2.isEmpty()) {
                            dateRange = date1 + " - " + date2;
                        } else {
                            dateRange = date1;
                        }

                    }
                    for (String dataSource : dataSources) {
                        if (dirtyName.contains(dataSource)) {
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
                    System.out.println(Arrays.toString(columns));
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

                // Find the maximum number of dates in any column
                int maxRows = dateMap.values().stream()
                        .mapToInt(Set::size)
                        .max()
                        .orElse(0);

                // Write data rows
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

