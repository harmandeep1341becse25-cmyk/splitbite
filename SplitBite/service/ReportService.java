package service;

import model.Expense;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService {
    // Generic method: accepts lists of any type.
    public <T> void printList(List<? extends T> items) {
        for (T item : items) System.out.println(item);
    }

    public void exportExpenses(List<Expense> expenses, String fileName) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            writer.write("Group ID,Group Name,Member,Total Bill,Individual Share");
            writer.newLine();
            for (Expense e : expenses) {
                writer.write(e.getGroupId()+","+csv(e.getGroupName())+","+csv(e.getMemberName())+","+
                        e.getTotalBill()+","+e.getIndividualShare());
                writer.newLine();
            }
        }
    }

    // FileReader + BufferedReader CSV reading demonstration.
    public void readCsv(String fileName) throws IOException {
        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = reader.readLine()) != null) System.out.println(line);
        }
    }

    // FileInputStream/FileOutputStream byte-copy demonstration.
    public void copyFile(String source, String destination) throws IOException {
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(destination)) {
            byte[] buffer = new byte[1024];
            int count;
            while ((count = in.read(buffer)) != -1) out.write(buffer,0,count);
        }
    }

    private String csv(String value) {
        return "\"" + value.replace("\"","\"\"") + "\"";
    }

    public List<Expense> sortedExpenses(List<Expense> expenses) {
        return expenses.stream()
                .filter(e -> e.getIndividualShare() >= 0)
                .sorted(Comparator.comparing(Expense::getGroupName))
                .distinct().limit(100).skip(0).collect(Collectors.toList());
    }
}
