package com.mall.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mall.dto.GoodsSalesDTO;
import com.mall.entity.Orders;
import com.mall.entity.User;
import com.mall.mapper.OrderMapper;
import com.mall.mapper.UserMapper;
import com.mall.service.ReportService;
import com.mall.service.WorkspaceService;
import com.mall.vo.*;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商家端数据统计分析与 Apache POI Excel 运营报表导出服务实现
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final WorkspaceService workspaceService;

    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = buildDateRange(begin, end);
        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            Double sum = orderMapper.sumTurnover(
                    LocalDateTime.of(date, LocalTime.MIN),
                    LocalDateTime.of(date, LocalTime.MAX),
                    Orders.COMPLETED);
            turnoverList.add(sum == null ? 0.0 : sum);
        }
        return TurnoverReportVO.builder()
                .dateList(joinStrings(dateList))
                .turnoverList(joinStrings(turnoverList))
                .build();
    }

    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = buildDateRange(begin, end);
        List<Long> newUserList = new ArrayList<>();
        List<Long> totalUserList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
            long total = userMapper.selectCount(new LambdaQueryWrapper<User>().le(User::getCreateTime, dayEnd));
            long newly = userMapper.selectCount(new LambdaQueryWrapper<User>()
                    .ge(User::getCreateTime, dayStart).le(User::getCreateTime, dayEnd));
            totalUserList.add(total);
            newUserList.add(newly);
        }
        return UserReportVO.builder()
                .dateList(joinStrings(dateList))
                .totalUserList(joinStrings(totalUserList))
                .newUserList(joinStrings(newUserList))
                .build();
    }

    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = buildDateRange(begin, end);
        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();
        int totalOrderCount = 0;
        int validOrderCount = 0;

        for (LocalDate date : dateList) {
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
            int total = Math.toIntExact(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                    .ge(Orders::getOrderTime, dayStart).le(Orders::getOrderTime, dayEnd)));
            int valid = Math.toIntExact(orderMapper.selectCount(new LambdaQueryWrapper<Orders>()
                    .eq(Orders::getStatus, Orders.COMPLETED)
                    .ge(Orders::getOrderTime, dayStart).le(Orders::getOrderTime, dayEnd)));
            orderCountList.add(total);
            validOrderCountList.add(valid);
            totalOrderCount += total;
            validOrderCount += valid;
        }

        double completionRate = totalOrderCount == 0 ? 0.0 : (double) validOrderCount / totalOrderCount;
        return OrderReportVO.builder()
                .dateList(joinStrings(dateList))
                .orderCountList(joinStrings(orderCountList))
                .validOrderCountList(joinStrings(validOrderCountList))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(completionRate)
                .build();
    }

    @Override
    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        List<GoodsSalesDTO> list = orderMapper.getSalesTop10(
                LocalDateTime.of(begin, LocalTime.MIN),
                LocalDateTime.of(end, LocalTime.MAX));
        String names = list.stream().map(GoodsSalesDTO::getName).collect(Collectors.joining(","));
        String numbers = list.stream().map(d -> String.valueOf(d.getNumber())).collect(Collectors.joining(","));
        return SalesTop10ReportVO.builder().nameList(names).numberList(numbers).build();
    }

    @Override
    public void exportBusinessData(HttpServletResponse response) {
        LocalDate dateBegin = LocalDate.now().minusDays(30);
        LocalDate dateEnd = LocalDate.now().minusDays(1);
        BusinessDataVO overview = workspaceService.getBusinessData(
                LocalDateTime.of(dateBegin, LocalTime.MIN),
                LocalDateTime.of(dateEnd, LocalTime.MAX));

        // 动态构建 XLSX 工作簿，摆脱对外部静态模板文件的强依赖
        try (XSSFWorkbook workbook = new XSSFWorkbook()) {
            XSSFSheet sheet = workbook.createSheet("近30日商城运营数据");
            XSSFRow titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("AI 智选商城运营数据报表（" + dateBegin + " 至 " + dateEnd + "）");

            XSSFRow summaryHeader = sheet.createRow(2);
            summaryHeader.createCell(0).setCellValue("总营业额(元)");
            summaryHeader.createCell(1).setCellValue("订单完成率");
            summaryHeader.createCell(2).setCellValue("新增会员数");
            summaryHeader.createCell(3).setCellValue("有效订单数");
            summaryHeader.createCell(4).setCellValue("平均客单价(元)");

            XSSFRow summaryVal = sheet.createRow(3);
            summaryVal.createCell(0).setCellValue(overview.getTurnover());
            summaryVal.createCell(1).setCellValue(overview.getOrderCompletionRate());
            summaryVal.createCell(2).setCellValue(overview.getNewUsers());
            summaryVal.createCell(3).setCellValue(overview.getValidOrderCount());
            summaryVal.createCell(4).setCellValue(overview.getUnitPrice());

            XSSFRow detailHeader = sheet.createRow(5);
            detailHeader.createCell(0).setCellValue("日期");
            detailHeader.createCell(1).setCellValue("营业额(元)");
            detailHeader.createCell(2).setCellValue("有效订单数");
            detailHeader.createCell(3).setCellValue("订单完成率");
            detailHeader.createCell(4).setCellValue("平均客单价(元)");
            detailHeader.createCell(5).setCellValue("新增会员数");

            for (int i = 0; i < 30; i++) {
                LocalDate date = dateBegin.plusDays(i);
                BusinessDataVO dayData = workspaceService.getBusinessData(
                        LocalDateTime.of(date, LocalTime.MIN),
                        LocalDateTime.of(date, LocalTime.MAX));
                XSSFRow row = sheet.createRow(6 + i);
                row.createCell(0).setCellValue(date.toString());
                row.createCell(1).setCellValue(dayData.getTurnover());
                row.createCell(2).setCellValue(dayData.getValidOrderCount());
                row.createCell(3).setCellValue(dayData.getOrderCompletionRate());
                row.createCell(4).setCellValue(dayData.getUnitPrice());
                row.createCell(5).setCellValue(dayData.getNewUsers());
            }

            String filename = URLEncoder.encode("AI商城近30日运营报表.xlsx", StandardCharsets.UTF_8);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment;filename=" + filename);
            try (ServletOutputStream out = response.getOutputStream()) {
                workbook.write(out);
            }
        } catch (IOException e) {
            log.error("导出运营报表 Excel 异常", e);
        }
    }

    private List<LocalDate> buildDateRange(LocalDate begin, LocalDate end) {
        List<LocalDate> list = new ArrayList<>();
        LocalDate cursor = begin;
        while (!cursor.isAfter(end)) {
            list.add(cursor);
            cursor = cursor.plusDays(1);
        }
        return list;
    }

    private String joinStrings(List<?> list) {
        return list.stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
