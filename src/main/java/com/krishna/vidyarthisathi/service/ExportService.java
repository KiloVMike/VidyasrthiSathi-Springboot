package com.krishna.vidyarthisathi.service;

import com.krishna.vidyarthisathi.entity.Assignment;
import com.krishna.vidyarthisathi.entity.Mark;
import com.krishna.vidyarthisathi.entity.User;
import com.krishna.vidyarthisathi.repository.UserRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExportService {

    private final UserRepository userRepository;
    private final AttendanceService attendanceService;
    private final ExamService examService;
    private final AssignmentService assignmentService;

    public ExportService(UserRepository userRepository,
                         AttendanceService attendanceService,
                         ExamService examService,
                         AssignmentService assignmentService) {
        this.userRepository = userRepository;
        this.attendanceService = attendanceService;
        this.examService = examService;
        this.assignmentService = assignmentService;
    }

    public byte[] exportAttendanceReportPdf() {
        List<User> students = getStudents();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            addTitle(doc, "Attendance Summary Report");
            PdfPTable table = new PdfPTable(3);
            addTableHeader(table, "Student", "Email", "Attendance %");
            for (User s : students) {
                double pct = attendanceService.getStudentAttendancePercentage(s.getId());
                table.addCell(s.getFullName());
                table.addCell(s.getEmail());
                table.addCell(String.format("%.2f%%", pct));
            }
            doc.add(table);
            doc.close();
        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed", e);
        }
        return out.toByteArray();
    }

    public byte[] exportMarksReportPdf() {
        List<User> students = getStudents();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document();
        try {
            PdfWriter.getInstance(doc, out);
            doc.open();
            addTitle(doc, "Student Marks Summary");
            PdfPTable table = new PdfPTable(4);
            addTableHeader(table, "Student", "Email", "Exams Taken", "Avg %");
            for (User s : students) {
                List<Mark> marks = examService.getMarksForStudent(s.getId());
                double avg = marks.stream()
                        .mapToDouble(m -> (double) m.getObtainedMarks() / m.getExam().getMaxMarks() * 100)
                        .average().orElse(0.0);
                table.addCell(s.getFullName());
                table.addCell(s.getEmail());
                table.addCell(String.valueOf(marks.size()));
                table.addCell(String.format("%.2f%%", avg));
            }
            doc.add(table);
            doc.close();
        } catch (Exception e) {
            throw new RuntimeException("PDF generation failed", e);
        }
        return out.toByteArray();
    }

    public byte[] exportAssignmentsExcel() {
        List<Assignment> assignments = assignmentService.findAll();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Assignments");
            org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
            String[] cols = {"Title", "Subject", "Due Date", "Priority", "Status", "Created By"};
            for (int i = 0; i < cols.length; i++) {
                org.apache.poi.ss.usermodel.Cell cell = header.createCell(i);
                cell.setCellValue(cols[i]);
                CellStyle style = wb.createCellStyle();
                style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
                style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                XSSFFont font = wb.createFont();
                font.setBold(true);
                style.setFont(font);
                cell.setCellStyle(style);
            }
            int rowNum = 1;
            for (Assignment a : assignments) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(a.getTitle());
                row.createCell(1).setCellValue(a.getSubject().getSubjectName());
                row.createCell(2).setCellValue(a.getDueDate().toString());
                row.createCell(3).setCellValue(a.getPriority());
                row.createCell(4).setCellValue(a.getStatus());
                row.createCell(5).setCellValue(a.getCreatedBy().getFullName());
            }
            for (int i = 0; i < cols.length; i++) sheet.autoSizeColumn(i);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Excel generation failed", e);
        }
    }

    public byte[] exportAttendanceReportExcel() {
        List<User> students = getStudents();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Attendance");
            org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Student");
            header.createCell(1).setCellValue("Email");
            header.createCell(2).setCellValue("Attendance %");
            int rowNum = 1;
            for (User s : students) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(s.getFullName());
                row.createCell(1).setCellValue(s.getEmail());
                row.createCell(2).setCellValue(attendanceService.getStudentAttendancePercentage(s.getId()));
            }
            for (int i = 0; i < 3; i++) sheet.autoSizeColumn(i);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Excel generation failed", e);
        }
    }

    public byte[] exportMarksReportExcel() {
        List<User> students = getStudents();
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            XSSFSheet sheet = wb.createSheet("Marks");
            org.apache.poi.ss.usermodel.Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Student");
            header.createCell(1).setCellValue("Email");
            header.createCell(2).setCellValue("Exams Taken");
            header.createCell(3).setCellValue("Avg %");
            int rowNum = 1;
            for (User s : students) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(rowNum++);
                List<Mark> marks = examService.getMarksForStudent(s.getId());
                double avg = marks.stream()
                        .mapToDouble(m -> (double) m.getObtainedMarks() / m.getExam().getMaxMarks() * 100)
                        .average().orElse(0.0);
                row.createCell(0).setCellValue(s.getFullName());
                row.createCell(1).setCellValue(s.getEmail());
                row.createCell(2).setCellValue(marks.size());
                row.createCell(3).setCellValue(avg);
            }
            for (int i = 0; i < 4; i++) sheet.autoSizeColumn(i);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Excel generation failed", e);
        }
    }

    private void addTitle(Document doc, String title) throws DocumentException {
        com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, Color.BLUE);
        Paragraph p = new Paragraph(title, titleFont);
        p.setAlignment(Paragraph.ALIGN_CENTER);
        p.setSpacingAfter(20);
        doc.add(p);
    }

    private void addTableHeader(PdfPTable table, String... headers) {
        com.lowagie.text.Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, headerFont));
            cell.setBackgroundColor(new Color(0, 102, 204));
            cell.setPadding(5);
            table.addCell(cell);
        }
    }

    private List<User> getStudents() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().getName().equals("ROLE_STUDENT"))
                .collect(Collectors.toList());
    }
}
