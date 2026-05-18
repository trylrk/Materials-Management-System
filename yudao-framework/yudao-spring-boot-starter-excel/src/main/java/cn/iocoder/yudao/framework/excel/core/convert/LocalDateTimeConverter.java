package cn.iocoder.yudao.framework.excel.core.convert;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.metadata.data.WriteCellData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * LocalDateTime 转换器
 *
 * 用于 EasyExcel 导出时，将 LocalDateTime 类型格式化为字符串
 *
 * @author 芋道源码
 */
public class LocalDateTimeConverter implements Converter<LocalDateTime> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Class<?> supportJavaTypeKey() {
        return LocalDateTime.class;
    }

    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<LocalDateTime> context) {
        LocalDateTime value = context.getValue();
        if (value == null) {
            return new WriteCellData<>("");
        }
        String formatted = value.format(FORMATTER);
        WriteCellData<String> cellData = new WriteCellData<>();
        cellData.setType(com.alibaba.excel.enums.CellDataTypeEnum.STRING);
        cellData.setStringValue(formatted);
        return cellData;
    }
}
