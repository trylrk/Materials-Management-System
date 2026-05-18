package cn.iocoder.yudao.module.wms.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

public interface ErrorCodeConstants {

    ErrorCode UNIT_NOT_EXISTS = new ErrorCode(1_020_001_000, "单位不存在");
    ErrorCode UNIT_NAME_DUPLICATE = new ErrorCode(1_020_001_001, "单位名称已存在");
    ErrorCode UNIT_USED = new ErrorCode(1_020_001_002, "单位已被引用，无法删除");

    ErrorCode PROJECT_NOT_EXISTS = new ErrorCode(1_020_002_000, "项目不存在");
    ErrorCode PROJECT_NAME_DUPLICATE = new ErrorCode(1_020_002_001, "项目名称已存在");
    ErrorCode PROJECT_CODE_DUPLICATE = new ErrorCode(1_020_002_002, "项目编号已存在");
    ErrorCode PROJECT_TIME_INVALID = new ErrorCode(1_020_002_003, "开始时间不能晚于结束时间");
    ErrorCode PROJECT_ENDED_CANNOT_UPDATE = new ErrorCode(1_020_002_004, "项目已结束，仅允许修改负责人/联系电话/备注");
    ErrorCode PROJECT_USED = new ErrorCode(1_020_002_005, "项目已被引用，无法删除");

    ErrorCode PRODUCT_NOT_EXISTS = new ErrorCode(1_020_003_000, "产品不存在");
    ErrorCode PRODUCT_NAME_DUPLICATE = new ErrorCode(1_020_003_001, "产品名称已存在");
    ErrorCode PRODUCT_USED = new ErrorCode(1_020_003_002, "产品已被引用，无法删除");
    ErrorCode PRODUCT_STOCK_NOT_EMPTY = new ErrorCode(1_020_003_003, "产品库存不为0，无法删除");
    ErrorCode PRODUCT_UNALLOCATED_STOCK_NOT_ENOUGH = new ErrorCode(1_020_003_004, "未分配库存不足");
    ErrorCode PRODUCT_TRANSFER_TARGET_PROJECT_INVALID = new ErrorCode(1_020_003_005, "目标项目不存在或已结束");
    ErrorCode PRODUCT_UNIT_NOT_EXISTS = new ErrorCode(1_020_003_006, "单位不存在");
    ErrorCode PRODUCT_TRANSFER_QTY_INVALID = new ErrorCode(1_020_003_007, "分配数量必须大于0");
    ErrorCode PRODUCT_STOCK_PROJECT_DUPLICATE = new ErrorCode(1_020_003_008, "产品库存明细中项目重复");
    ErrorCode PRODUCT_STOCK_NOT_EXISTS = new ErrorCode(1_020_003_009, "产品库存明细不存在");
    ErrorCode PRODUCT_STOCK_QTY_NOT_ZERO = new ErrorCode(1_020_003_010, "库存不为0，无法删除");
    ErrorCode PRODUCT_STOCK_LIST_EMPTY = new ErrorCode(1_020_003_011, "库存明细列表不能为空");
    ErrorCode PRODUCT_STOCK_TOTAL_MISMATCH = new ErrorCode(1_020_003_012, "库存明细合计({0})与产品总库存({1})不一致");
    ErrorCode PRODUCT_STOCK_PROJECT_NOT_IN_PROGRESS = new ErrorCode(1_020_003_013, "项目不在进行中，无法分配库存");
    ErrorCode PRODUCT_TOTAL_STOCK_CANNOT_DECREASE = new ErrorCode(1_020_003_014, "总库存不能小于原始值");

    ErrorCode PRODUCT_BOM_MATERIAL_NOT_EXISTS = new ErrorCode(1_020_004_000, "BOM中的材料不存在");
    ErrorCode PRODUCT_BOM_UNIT_QTY_INVALID = new ErrorCode(1_020_004_001, "单品用量必须大于0");
    ErrorCode PRODUCT_BOM_MATERIAL_DUPLICATE = new ErrorCode(1_020_004_002, "BOM中材料重复");

    ErrorCode PRODUCT_OUT_NOT_EXISTS = new ErrorCode(1_020_005_000, "出库申请不存在");
    ErrorCode PRODUCT_OUT_NO_DUPLICATE = new ErrorCode(1_020_005_001, "出库单号已存在");
    ErrorCode PRODUCT_OUT_STATUS_INVALID = new ErrorCode(1_020_005_002, "出库状态不正确");
    ErrorCode PRODUCT_OUT_APPLY_QTY_INVALID = new ErrorCode(1_020_005_003, "申请数量必须大于0");
    ErrorCode PRODUCT_OUT_STOCK_NOT_ENOUGH = new ErrorCode(1_020_005_004, "库存不足");

    ErrorCode PRODUCT_IN_NOT_EXISTS = new ErrorCode(1_020_006_000, "入库单不存在");

    // ==================== 材料模块 ====================
    ErrorCode MATERIAL_NOT_EXISTS = new ErrorCode(1_020_007_000, "材料不存在");
    ErrorCode MATERIAL_NAME_DUPLICATE = new ErrorCode(1_020_007_001, "材料名称已存在");
    ErrorCode MATERIAL_UNIT_NOT_EXISTS = new ErrorCode(1_020_007_002, "单位不存在");
    ErrorCode MATERIAL_STOCK_NOT_EMPTY = new ErrorCode(1_020_007_003, "材料库存不为0，无法删除");
    ErrorCode MATERIAL_USED = new ErrorCode(1_020_007_004, "材料已被引用，无法删除");

    // ==================== 材料入库模块 ====================
    ErrorCode MATERIAL_IN_NOT_EXISTS = new ErrorCode(1_020_008_000, "入库单不存在");
    ErrorCode MATERIAL_IN_NO_DUPLICATE = new ErrorCode(1_020_008_001, "入库单号已存在");
    ErrorCode MATERIAL_IN_STATUS_NOT_DRAFT = new ErrorCode(1_020_008_002, "非草稿状态，不允许修改或删除");
    ErrorCode MATERIAL_IN_STATUS_NOT_CONFIRM = new ErrorCode(1_020_008_003, "只能作废已确认的入库单");
    ErrorCode MATERIAL_IN_ITEM_EMPTY = new ErrorCode(1_020_008_004, "入库明细不能为空");
    ErrorCode MATERIAL_IN_QTY_INVALID = new ErrorCode(1_020_008_005, "入库数量必须大于0");

    // ========== 工具模块 ==========
    ErrorCode TOOLS_NOT_EXISTS = new ErrorCode(1_020_009_000, "工具不存在");
    ErrorCode TOOL_BORROW_NOT_EXISTS = new ErrorCode(1_020_009_001, "工具借出归还不存在");
    ErrorCode TOOLS_BORROW_NUM_INVALID = new ErrorCode(1_020_009_002, "借出数量必须大于0");
    ErrorCode TOOLS_STOCK_NOT_ENOUGH = new ErrorCode(1_020_009_003, "工具库存不足");
    ErrorCode TOOLS_BORROWED_NOT_ZERO = new ErrorCode(1_020_009_004, "工具仍有未归还，无法删除");
    ErrorCode TOOLS_NAME_DUPLICATE = new ErrorCode(1_020_009_005, "工具名称已存在");

    ErrorCode MATERIAL_OUT_NOT_EXISTS = new ErrorCode(1_020_010_000, "材料出库单不存在");
    ErrorCode MATERIAL_OUT_NO_DUPLICATE = new ErrorCode(1_020_010_001, "材料出库单号已存在");
    ErrorCode MATERIAL_OUT_STATUS_NOT_DRAFT = new ErrorCode(1_020_010_002, "非草稿状态，不允许修改或删除");
    ErrorCode MATERIAL_OUT_STATUS_NOT_CONFIRM = new ErrorCode(1_020_010_003, "只能作废已确认的出库单");
    ErrorCode MATERIAL_OUT_ITEM_EMPTY = new ErrorCode(1_020_010_004, "出库明细不能为空");

    ErrorCode MATERIAL_CHECK_NOT_EXISTS = new ErrorCode(1_020_011_000, "材料盘点单不存在");
    ErrorCode MATERIAL_CHECK_NO_DUPLICATE = new ErrorCode(1_020_011_001, "材料盘点单号已存在");
    ErrorCode MATERIAL_CHECK_STATUS_NOT_DRAFT = new ErrorCode(1_020_011_002, "非草稿状态，不允许修改或删除");
    ErrorCode MATERIAL_CHECK_STATUS_NOT_CONFIRM = new ErrorCode(1_020_011_003, "只能作废已确认的盘点单");
    ErrorCode MATERIAL_CHECK_ITEM_EMPTY = new ErrorCode(1_020_011_004, "盘点明细不能为空");
    ErrorCode REMINDER_NOT_EXISTS = new ErrorCode(1_020_012_000, "提醒不存在");
    ErrorCode REMINDER_ADVANCE_DAYS_INVALID = new ErrorCode(1_020_012_001, "提前提醒天数不能小于 0");
    ErrorCode REMINDER_REMIND_START_TIME_INVALID = new ErrorCode(1_020_012_002, "截止日期减去提醒天数不能早于今天");
    ErrorCode PROJECT_OUT_NOT_EXISTS = new ErrorCode(1_020_013_000, "项目出库单不存在");
    ErrorCode PROJECT_OUT_NO_DUPLICATE = new ErrorCode(1_020_013_001, "项目出库单号已存在");
    ErrorCode PROJECT_OUT_STATUS_NOT_DRAFT = new ErrorCode(1_020_013_002, "非草稿状态，不允许修改、删除或提交");
    ErrorCode PROJECT_OUT_STATUS_NOT_PENDING = new ErrorCode(1_020_013_003, "只能审核待审核的项目出库单");
    ErrorCode PROJECT_OUT_ITEM_EMPTY = new ErrorCode(1_020_013_004, "项目出库明细不能为空");
    ErrorCode PROJECT_OUT_ITEM_TYPE_INVALID = new ErrorCode(1_020_013_005, "项目出库物资类型不正确");
    ErrorCode PROJECT_OUT_ITEM_DUPLICATE = new ErrorCode(1_020_013_006, "同一张项目出库单中不能重复选择相同物资");
    ErrorCode PROJECT_OUT_MATERIAL_ONLY_SUPPORT_AUXILIARY = new ErrorCode(1_020_013_007, "项目出库只能选择辅材");
    ErrorCode PROJECT_OUT_PROJECT_NOT_IN_PROGRESS = new ErrorCode(1_020_013_008, "项目不在进行中，不允许项目出库");
    ErrorCode PROJECT_OUT_STOCK_NOT_ENOUGH = new ErrorCode(1_020_013_009, "库存不足，无法完成项目出库");
    ErrorCode PROJECT_OUT_REVIEW_COMMENT_REQUIRED = new ErrorCode(1_020_013_010, "驳回时必须填写审核意见");
}
