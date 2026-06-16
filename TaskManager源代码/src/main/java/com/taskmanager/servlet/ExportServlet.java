package com.taskmanager.servlet;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.taskmanager.dao.TaskDAO;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * 数据导出Servlet - 导出任务数据为Excel
 */
@WebServlet("/export/*")
public class ExportServlet extends HttpServlet {
    private TaskDAO taskDAO = new TaskDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null) {
            pathInfo = "/";
        }

        switch (pathInfo) {
            case "/excel":
                exportToExcel(request, response);
                break;
            case "/pdf":
                exportToPdf(request, response);
                break;
            case "/csv":
                exportToCsv(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /**
     * 导出任务数据到Excel
     */
    private void exportToExcel(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }

        // 获取筛选参数
        String status = request.getParameter("status");
        String priority = request.getParameter("priority");

        // 获取所有任务
        List<Task> allTasks = taskDAO.findAll();

        // 应用筛选
        if (status != null && !status.isEmpty()) {
            allTasks.removeIf(task -> !status.equals(task.getStatus()));
        }
        if (priority != null && !priority.isEmpty()) {
            allTasks.removeIf(task -> !priority.equals(task.getPriority()));
        }

        // 创建Excel工作簿
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("任务列表");

        // 创建标题样式
        CellStyle headerStyle = workbook.createCellStyle();
        org.apache.poi.ss.usermodel.Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerFont.setFontHeightInPoints((short) 12);
        headerFont.setColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);

        // 创建数据样式
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setBorderRight(BorderStyle.THIN);
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        dataStyle.setWrapText(true);

        // 创建日期样式
        CellStyle dateStyle = workbook.createCellStyle();
        dateStyle.cloneStyleFrom(dataStyle);
        CreationHelper createHelper = workbook.getCreationHelper();
        dateStyle.setDataFormat(createHelper.createDataFormat().getFormat("yyyy-mm-dd hh:mm"));

        // 创建表头
        Row headerRow = sheet.createRow(0);
        String[] headers = {"任务ID", "标题", "描述", "状态", "优先级", "创建人", "负责人", "创建时间", "截止日期", "更新时间"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 设置列宽
        sheet.setColumnWidth(0, 3000);  // ID
        sheet.setColumnWidth(1, 8000);  // 标题
        sheet.setColumnWidth(2, 12000); // 描述
        sheet.setColumnWidth(3, 3000);  // 状态
        sheet.setColumnWidth(4, 3000);  // 优先级
        sheet.setColumnWidth(5, 4000);  // 创建人
        sheet.setColumnWidth(6, 6000);  // 负责人
        sheet.setColumnWidth(7, 5000);  // 创建时间
        sheet.setColumnWidth(8, 5000);  // 截止日期
        sheet.setColumnWidth(9, 5000);  // 更新时间

        // 填充数据
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int rowNum = 1;

        for (Task task : allTasks) {
            Row row = sheet.createRow(rowNum++);

            // 任务ID
            Cell cell0 = row.createCell(0);
            cell0.setCellValue(task.getTaskId());
            cell0.setCellStyle(dataStyle);

            // 标题
            Cell cell1 = row.createCell(1);
            cell1.setCellValue(task.getTitle());
            cell1.setCellStyle(dataStyle);

            // 描述
            Cell cell2 = row.createCell(2);
            cell2.setCellValue(task.getDescription() != null ? task.getDescription() : "");
            cell2.setCellStyle(dataStyle);

            // 状态
            Cell cell3 = row.createCell(3);
            String statusText = "pending".equals(task.getStatus()) ? "待处理" :
                              "in_progress".equals(task.getStatus()) ? "进行中" : "已完成";
            cell3.setCellValue(statusText);
            cell3.setCellStyle(dataStyle);

            // 优先级
            Cell cell4 = row.createCell(4);
            String priorityText = "high".equals(task.getPriority()) ? "高" :
                                "medium".equals(task.getPriority()) ? "中" : "低";
            cell4.setCellValue(priorityText);
            cell4.setCellStyle(dataStyle);

            // 创建人
            Cell cell5 = row.createCell(5);
            cell5.setCellValue(task.getCreatorName() != null ? task.getCreatorName() : "");
            cell5.setCellStyle(dataStyle);

            // 负责人
            Cell cell6 = row.createCell(6);
            if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
                StringBuilder assignees = new StringBuilder();
                for (User assignee : task.getAssignees()) {
                    if (assignees.length() > 0) {
                        assignees.append(", ");
                    }
                    assignees.append(assignee.getNickname());
                }
                cell6.setCellValue(assignees.toString());
            } else {
                cell6.setCellValue("未分配");
            }
            cell6.setCellStyle(dataStyle);

            // 创建时间
            Cell cell7 = row.createCell(7);
            if (task.getCreatedAt() != null) {
                cell7.setCellValue(sdf.format(task.getCreatedAt()));
            }
            cell7.setCellStyle(dataStyle);

            // 截止日期
            Cell cell8 = row.createCell(8);
            if (task.getDeadline() != null) {
                cell8.setCellValue(sdf.format(task.getDeadline()));
            }
            cell8.setCellStyle(dataStyle);

            // 更新时间
            Cell cell9 = row.createCell(9);
            if (task.getUpdatedAt() != null) {
                cell9.setCellValue(sdf.format(task.getUpdatedAt()));
            }
            cell9.setCellStyle(dataStyle);
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");

        // 生成文件名
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
        String fileName = "tasks_" + timestamp + ".xlsx";

        // 处理中文文件名
        String encodedFileName = new String(fileName.getBytes("UTF-8"), "ISO-8859-1");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");

        // 写入输出流
        try (OutputStream out = response.getOutputStream()) {
            workbook.write(out);
            out.flush();
        } finally {
            workbook.close();
        }
    }

    /**
     * 导出任务数据到PDF
     */
    private void exportToPdf(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }

        // 获取筛选参数
        String status = request.getParameter("status");
        String priority = request.getParameter("priority");

        // 获取所有任务
        List<Task> allTasks = taskDAO.findAll();

        // 应用筛选
        if (status != null && !status.isEmpty()) {
            allTasks.removeIf(task -> !status.equals(task.getStatus()));
        }
        if (priority != null && !priority.isEmpty()) {
            allTasks.removeIf(task -> !priority.equals(task.getPriority()));
        }

        // 设置响应头
        response.setContentType("application/pdf");
        response.setCharacterEncoding("UTF-8");

        // 生成文件名
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
        String fileName = "tasks_" + timestamp + ".pdf";

        // 处理中文文件名
        String encodedFileName = new String(fileName.getBytes("UTF-8"), "ISO-8859-1");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");

        // 创建PDF文档
        Document document = new Document();

        try {
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            // 设置中文字体
            BaseFont bfChinese = BaseFont.createFont("STSong-Light", "UniGB-UCS2-H", BaseFont.NOT_EMBEDDED);
            Font titleFont = new Font(bfChinese, 18, Font.BOLD);
            Font headerFont = new Font(bfChinese, 12, Font.BOLD);
            Font contentFont = new Font(bfChinese, 10, Font.NORMAL);

            // 添加标题
            Paragraph title = new Paragraph("任务列表", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            title.setSpacingAfter(20);
            document.add(title);

            // 创建表格（10列）
            PdfPTable table = new PdfPTable(10);
            table.setWidthPercentage(100);
            table.setSpacingBefore(10f);
            table.setSpacingAfter(10f);

            // 设置列宽
            float[] columnWidths = {5f, 10f, 15f, 8f, 8f, 8f, 10f, 10f, 10f, 10f};
            table.setWidths(columnWidths);

            // 添加表头
            String[] headers = {"ID", "标题", "描述", "状态", "优先级", "创建人", "负责人", "创建时间", "截止日期", "更新时间"};
            for (String header : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setPadding(5);
                table.addCell(cell);
            }

            // 添加数据
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            for (Task task : allTasks) {
                // 任务ID
                table.addCell(new Phrase(String.valueOf(task.getTaskId()), contentFont));

                // 标题
                table.addCell(new Phrase(task.getTitle() != null ? task.getTitle() : "", contentFont));

                // 描述
                String desc = task.getDescription() != null ? task.getDescription() : "";
                if (desc.length() > 50) {
                    desc = desc.substring(0, 47) + "...";
                }
                table.addCell(new Phrase(desc, contentFont));

                // 状态
                String statusText = "pending".equals(task.getStatus()) ? "待处理" :
                                  "in_progress".equals(task.getStatus()) ? "进行中" : "已完成";
                table.addCell(new Phrase(statusText, contentFont));

                // 优先级
                String priorityText = "high".equals(task.getPriority()) ? "高" :
                                    "medium".equals(task.getPriority()) ? "中" : "低";
                table.addCell(new Phrase(priorityText, contentFont));

                // 创建人
                table.addCell(new Phrase(task.getCreatorName() != null ? task.getCreatorName() : "", contentFont));

                // 负责人
                if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
                    StringBuilder assignees = new StringBuilder();
                    for (User assignee : task.getAssignees()) {
                        if (assignees.length() > 0) {
                            assignees.append(", ");
                        }
                        assignees.append(assignee.getNickname());
                    }
                    table.addCell(new Phrase(assignees.toString(), contentFont));
                } else {
                    table.addCell(new Phrase("未分配", contentFont));
                }

                // 创建时间
                table.addCell(new Phrase(task.getCreatedAt() != null ? sdf.format(task.getCreatedAt()) : "", contentFont));

                // 截止日期
                table.addCell(new Phrase(task.getDeadline() != null ? sdf.format(task.getDeadline()) : "", contentFont));

                // 更新时间
                table.addCell(new Phrase(task.getUpdatedAt() != null ? sdf.format(task.getUpdatedAt()) : "", contentFont));
            }

            document.add(table);

        } catch (DocumentException e) {
            throw new IOException("PDF生成失败", e);
        } finally {
            document.close();
        }
    }

    /**
     * 导出任务数据到CSV
     */
    private void exportToCsv(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录");
            return;
        }

        // 获取筛选参数
        String status = request.getParameter("status");
        String priority = request.getParameter("priority");

        // 获取所有任务
        List<Task> allTasks = taskDAO.findAll();

        // 应用筛选
        if (status != null && !status.isEmpty()) {
            allTasks.removeIf(task -> !status.equals(task.getStatus()));
        }
        if (priority != null && !priority.isEmpty()) {
            allTasks.removeIf(task -> !priority.equals(task.getPriority()));
        }

        // 设置响应头
        response.setContentType("text/csv");
        response.setCharacterEncoding("UTF-8");

        // 生成文件名
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new java.util.Date());
        String fileName = "tasks_" + timestamp + ".csv";

        // 处理中文文件名
        String encodedFileName = new String(fileName.getBytes("UTF-8"), "ISO-8859-1");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + encodedFileName + "\"");

        // 写入BOM以支持Excel正确识别UTF-8
        OutputStream out = response.getOutputStream();
        out.write(0xEF);
        out.write(0xBB);
        out.write(0xBF);

        // 构建CSV内容
        StringBuilder csv = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        // 添加表头
        csv.append("任务ID,标题,描述,状态,优先级,创建人,负责人,创建时间,截止日期,更新时间\n");

        // 添加数据
        for (Task task : allTasks) {
            csv.append(escapeCsv(String.valueOf(task.getTaskId()))).append(",");
            csv.append(escapeCsv(task.getTitle())).append(",");
            csv.append(escapeCsv(task.getDescription())).append(",");

            // 状态
            String statusText = "pending".equals(task.getStatus()) ? "待处理" :
                              "in_progress".equals(task.getStatus()) ? "进行中" : "已完成";
            csv.append(escapeCsv(statusText)).append(",");

            // 优先级
            String priorityText = "high".equals(task.getPriority()) ? "高" :
                                "medium".equals(task.getPriority()) ? "中" : "低";
            csv.append(escapeCsv(priorityText)).append(",");

            // 创建人
            csv.append(escapeCsv(task.getCreatorName())).append(",");

            // 负责人
            if (task.getAssignees() != null && !task.getAssignees().isEmpty()) {
                StringBuilder assignees = new StringBuilder();
                for (User assignee : task.getAssignees()) {
                    if (assignees.length() > 0) {
                        assignees.append(", ");
                    }
                    assignees.append(assignee.getNickname());
                }
                csv.append(escapeCsv(assignees.toString())).append(",");
            } else {
                csv.append("未分配,");
            }

            // 日期字段
            csv.append(task.getCreatedAt() != null ? sdf.format(task.getCreatedAt()) : "").append(",");
            csv.append(task.getDeadline() != null ? sdf.format(task.getDeadline()) : "").append(",");
            csv.append(task.getUpdatedAt() != null ? sdf.format(task.getUpdatedAt()) : "").append("\n");
        }

        // 写入输出流
        out.write(csv.toString().getBytes("UTF-8"));
        out.flush();
    }

    /**
     * CSV字段转义
     */
    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        // 如果包含逗号、引号或换行符，需要用引号包围并转义内部引号
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
