# Task 6 — Polish Bank Lookup

## Open in IntelliJ IDEA

Open this folder or its `pom.xml` in IntelliJ IDEA and select a JDK 8 project SDK. The project has no application dependencies. Run `BankLookup.main()` from `src/main/java/BankLookup.java`.

## Compile and run from a terminal

With a JDK 8 installed, run these commands from this project folder:

```text
javac -encoding UTF-8 -source 1.8 -target 1.8 -d target/classes src/main/java/BankLookup.java
java -cp target/classes BankLookup
```

Enter exactly three digits when prompted. The program needs an internet connection to retrieve the current NBP data.

## NBP source and file format

The program downloads the official file from:

<https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt>

The live response declares `ISO-8859-2` and is a tab-separated text file with 32 fields per row. The first field contains the abbreviated bank identifier, the second field contains the bank name, and the fifth field contains the eight-digit settlement code. The program compares the first three digits of the first field with the user's input and reads the bank name from the second field. It decodes the response in its original declared encoding and does not rewrite or save the downloaded data.

The file includes multiple branch rows for a bank. The program reads all matching rows and removes duplicate names. If more than one distinct name matches the same prefix, it reports the ambiguity and lists the candidates instead of choosing one.

## How the program works

1. It checks that the input is exactly three digits.
2. It downloads the NBP file with Java's built-in `HttpURLConnection`, using connection and read timeouts.
3. It splits each row on tab characters while preserving empty fields.
4. It extracts the first three digits from field 1 (Java index `0`), checks them against the input, and takes the name from field 2 (Java index `1`).
5. It reports a unique bank, ambiguous names, no matching record, invalid input, or a download/read error.
