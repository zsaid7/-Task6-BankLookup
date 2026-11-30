# Task 6 – Polish Bank Lookup

## Description

This Java program identifies a Polish bank using the first three digits of a bank account number.

It downloads the official bank information file from the National Bank of Poland (NBP), searches for matching records and displays the abbreviated bank number and bank name.

## How to run

You need Java 8 or later and an internet connection.

Open a terminal in this folder and execute:

```bash
javac BankLookup.java
java BankLookup
```

Enter exactly three digits when prompted.

## NBP data source

https://ewib.nbp.pl/plewibnra?dokNazwa=plewibnra.txt

## Features

- Validates user input.
- Downloads the current NBP bank information file.
- Reads the tab-separated records.
- Identifies the abbreviated bank number and bank name.
- Removes duplicate bank names.
- Handles multiple matches, invalid input and download errors.

## Example

Input:
```text
101
```

Output:
```text
Bank: 101 — Narodowy Bank Polski
```
