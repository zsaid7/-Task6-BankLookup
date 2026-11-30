import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class BankLookup {
    private static final String NBP_FILE_URL =
            "https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt";
    private static final Charset NBP_CHARSET = Charset.forName("ISO-8859-2");

    public static void main(String[] args) {
        Scanner keyboard = new Scanner(System.in);
        System.out.print("Enter the first three digits of the Polish bank account number: ");
        if (!keyboard.hasNextLine()) {
            System.out.println("No input was entered.");
            return;
        }
        String prefix = keyboard.nextLine().trim();

        if (!prefix.matches("[0-9]{3}")) {
            System.out.println("Invalid input. Please enter exactly three digits (0-9).");
            return;
        }

        try {
            List<BankRecord> banks = findBanks(prefix);
            if (banks.isEmpty()) {
                System.out.println("No bank record was found for prefix " + prefix + ".");
            } else if (banks.size() == 1) {
                BankRecord bank = banks.get(0);
                System.out.println("Bank: " + bank.abbreviatedNumber + " — " + bank.name);
            } else {
                System.out.println("More than one bank name matches prefix " + prefix
                        + "; the result is ambiguous:");
                for (BankRecord bank : banks) {
                    System.out.println("- " + bank.abbreviatedNumber + " — " + bank.name);
                }
            }
        } catch (IOException exception) {
            System.out.println("Could not download or read the NBP file: " + exception.getMessage());
        }
    }

    private static List<BankRecord> findBanks(String prefix) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(NBP_FILE_URL).openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(15000);
        connection.setRequestMethod("GET");
        Map<String, BankRecord> banksByName = new LinkedHashMap<String, BankRecord>();

        try {
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("the NBP server returned HTTP status " + status);
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), NBP_CHARSET))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    // The NBP file uses tab-separated columns, including empty columns.
                    String[] columns = line.split("\\t", -1);
                    if (columns.length >= 2) {
                        String firstColumn = columns[0].trim();
                        if (firstColumn.length() < 3) {
                            continue;
                        }

                        String abbreviatedNumber = firstColumn.substring(0, 3);
                        if (abbreviatedNumber.matches("[0-9]{3}")
                                && abbreviatedNumber.equals(prefix)) {
                            String bankName = columns[1].trim();
                            if (!bankName.isEmpty()) {
                                // Branch rows repeat the bank. Keep each distinct name once.
                                banksByName.put(bankName,
                                        new BankRecord(abbreviatedNumber, bankName));
                            }
                        }
                    }
                }
            }
        } finally {
            connection.disconnect();
        }

        return new ArrayList<BankRecord>(banksByName.values());
    }

    private static class BankRecord {
        private final String abbreviatedNumber;
        private final String name;

        private BankRecord(String abbreviatedNumber, String name) {
            this.abbreviatedNumber = abbreviatedNumber;
            this.name = name;
        }
    }
}
