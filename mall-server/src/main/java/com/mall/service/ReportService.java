package com.mall.service;

import com.mall.vo.OrderReportVO;
import com.mall.vo.SalesTop10ReportVO;
import com.mall.vo.TurnoverReportVO;
import com.mall.vo.UserReportVO;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDate;

/**
 * 商家端数据统计与 Excel 报表导出服务接口
 */
public interface ReportService {

    TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end);

    UserReportVO getUserStatistics(LocalDate begin, LocalDate end);

    OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end);

    SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end);

    void exportBusinessData(HttpServletResponse response);
}
