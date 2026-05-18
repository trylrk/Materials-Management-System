package cn.iocoder.yudao.module.wms.service.project;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.security.core.util.SecurityFrameworkUtils;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectPageReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectSaveReqVO;
import cn.iocoder.yudao.module.wms.controller.admin.project.vo.WmsProjectSimpleRespVO;
import cn.iocoder.yudao.module.wms.dal.dataobject.project.WmsProjectDO;
import cn.iocoder.yudao.module.wms.dal.mysql.project.WmsProjectMapper;
import com.mzt.logapi.context.LogRecordContext;
import com.mzt.logapi.service.impl.DiffParseFunction;
import com.mzt.logapi.starter.annotation.LogRecord;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.wms.enums.ErrorCodeConstants.*;
import static cn.iocoder.yudao.module.wms.enums.LogRecordConstants.*;
import static cn.iocoder.yudao.module.wms.enums.WmsProjectStatusEnum.FINISHED;
import static cn.iocoder.yudao.module.wms.enums.WmsProjectStatusEnum.IN_PROGRESS;

@Service
@Slf4j
public class WmsProjectServiceImpl implements WmsProjectService {

    @Resource
    private WmsProjectMapper projectMapper;

    @Resource
    private JdbcTemplate jdbcTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_TYPE, subType = WMS_PROJECT_CREATE_SUB_TYPE, bizNo = "{{#project.id}}",
            success = WMS_PROJECT_CREATE_SUCCESS)
    public Long createProject(WmsProjectSaveReqVO createReqVO) {
        validateProjectTime(createReqVO.getStartTime(), createReqVO.getEndTime());
        validateProjectNameUnique(null, createReqVO.getName());
        validateProjectCodeUnique(null, createReqVO.getCode());

        WmsProjectDO project = BeanUtils.toBean(createReqVO, WmsProjectDO.class);
        if (project.getProjectStatus() == null) {
            project.setProjectStatus(IN_PROGRESS.getValue());
        }
        if (project.getStatus() == null) {
            project.setStatus(1);
        }
        projectMapper.insert(project);

        LogRecordContext.putVariable("project", project);
        return project.getId();
    }

    @Override
    @LogRecord(type = WMS_PROJECT_TYPE, subType = WMS_PROJECT_UPDATE_SUB_TYPE, bizNo = "{{#updateReqVO.id}}",
            success = WMS_PROJECT_UPDATE_SUCCESS)
    public void updateProject(WmsProjectSaveReqVO updateReqVO) {
        WmsProjectDO project = validateProjectExists(updateReqVO.getId());
        validateProjectTime(updateReqVO.getStartTime(), updateReqVO.getEndTime());
        validateProjectNameUnique(updateReqVO.getId(), updateReqVO.getName());
        validateProjectCodeUnique(updateReqVO.getId(), updateReqVO.getCode());
        validateProjectCanUpdate(project, updateReqVO);

        WmsProjectDO updateObj = BeanUtils.toBean(updateReqVO, WmsProjectDO.class);
        projectMapper.updateById(updateObj);

        LogRecordContext.putVariable(DiffParseFunction.OLD_OBJECT, BeanUtils.toBean(project, WmsProjectSaveReqVO.class));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_TYPE, subType = WMS_PROJECT_DELETE_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_PROJECT_DELETE_SUCCESS)
    public void deleteProject(Long id) {
        WmsProjectDO project = validateProjectExists(id);
        validateProjectNotUsed(id);
        jdbcTemplate.update("DELETE FROM zn_wms_project WHERE id = ?", id);
        LogRecordContext.putVariable("project", project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @LogRecord(type = WMS_PROJECT_TYPE, subType = WMS_PROJECT_FINISH_SUB_TYPE, bizNo = "{{#id}}",
            success = WMS_PROJECT_FINISH_SUCCESS)
    public void finishProject(Long id) {
        WmsProjectDO project = validateProjectExists(id);
        WmsProjectDO updateObj = new WmsProjectDO();
        updateObj.setId(id);
        updateObj.setProjectStatus(FINISHED.getValue());
        projectMapper.updateById(updateObj);
        LogRecordContext.putVariable("project", project);
    }

    @Override
    public WmsProjectDO getProject(Long id) {
        return projectMapper.selectById(id);
    }

    @Override
    public PageResult<WmsProjectDO> getProjectPage(WmsProjectPageReqVO pageReqVO) {
        log.info("【项目列表Service】搜索name: {}, code: {}", pageReqVO.getName(), pageReqVO.getCode());
        PageResult<WmsProjectDO> result = projectMapper.selectPage(pageReqVO);
        log.info("【项目列表Service】查询到 {} 条记录", result.getTotal());
        return result;
    }

    @Override
    public List<WmsProjectSimpleRespVO> getProjectSimpleList() {
        List<WmsProjectDO> list = projectMapper.selectListByStatus(1);
        return list.stream()
                .map(project -> {
                    WmsProjectSimpleRespVO vo = new WmsProjectSimpleRespVO();
                    vo.setId(project.getId());
                    vo.setName(project.getName());
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public PageResult<WmsProjectDO> getMyProjectPage(WmsProjectPageReqVO pageReqVO) {
        Long userId = SecurityFrameworkUtils.getLoginUserId();
        log.info("【我的项目Service】当前用户ID: {}, 搜索name: {}, code: {}", 
            userId, pageReqVO.getName(), pageReqVO.getCode());
        PageResult<WmsProjectDO> result = projectMapper.selectMyProjectPage(pageReqVO, userId);
        log.info("【我的项目Service】查询到 {} 条记录", result.getTotal());
        return result;
    }

    private WmsProjectDO validateProjectExists(Long id) {
        WmsProjectDO project = projectMapper.selectById(id);
        if (project == null) {
            throw exception(PROJECT_NOT_EXISTS);
        }
        return project;
    }

    private void validateProjectNameUnique(Long id, String name) {
        if (StrUtil.isBlank(name)) {
            return;
        }
        WmsProjectDO project = projectMapper.selectByName(name);
        if (project == null) {
            return;
        }
        if (id == null || !project.getId().equals(id)) {
            throw exception(PROJECT_NAME_DUPLICATE);
        }
    }

    private void validateProjectCodeUnique(Long id, String code) {
        if (StrUtil.isBlank(code)) {
            return;
        }
        WmsProjectDO project = projectMapper.selectByCode(code);
        if (project == null) {
            return;
        }
        if (id == null || !project.getId().equals(id)) {
            throw exception(PROJECT_CODE_DUPLICATE);
        }
    }

    private void validateProjectTime(LocalDateTime startTime, LocalDateTime endTime) {
        if (startTime == null || endTime == null) {
            return;
        }
        if (startTime.isAfter(endTime)) {
            throw exception(PROJECT_TIME_INVALID);
        }
    }

    private void validateProjectCanUpdate(WmsProjectDO project, WmsProjectSaveReqVO updateReqVO) {
        if (!FINISHED.getValue().equals(project.getProjectStatus())) {
            return;
        }
        boolean allowed = StrUtil.equals(project.getName(), updateReqVO.getName())
                && StrUtil.equals(project.getCode(), updateReqVO.getCode())
                && isSameDate(project.getStartTime(), updateReqVO.getStartTime())
                && isSameDate(project.getEndTime(), updateReqVO.getEndTime())
                && ((project.getProjectStatus() == null && updateReqVO.getProjectStatus() == null) || (project.getProjectStatus() != null && project.getProjectStatus().equals(updateReqVO.getProjectStatus())));
        if (!allowed) {
            throw exception(PROJECT_ENDED_CANNOT_UPDATE);
        }
    }

    private boolean isSameDate(LocalDateTime oldValue, LocalDateTime newValue) {
        if (oldValue == null && newValue == null) {
            return true;
        }
        if (oldValue == null || newValue == null) {
            return false;
        }
        return oldValue.toLocalDate().equals(newValue.toLocalDate());
    }

    private void validateProjectNotUsed(Long id) {
        if (countUsed("zn_wms_product_stock", id) > 0
                || countUsed("zn_wms_project_out", id) > 0
                || countUsed("zn_wms_tool_loan", id) > 0) {
            throw exception(PROJECT_USED);
        }
    }

    private long countUsed(String tableName, Long projectId) {
        if (!existsTable(tableName) || !existsColumn(tableName, "project_id")) {
            return 0;
        }
        boolean hasDeleted = existsColumn(tableName, "deleted");
        String sql = hasDeleted ?
                "SELECT COUNT(1) FROM " + tableName + " WHERE project_id = ? AND deleted = b'0'" :
                "SELECT COUNT(1) FROM " + tableName + " WHERE project_id = ?";
        Long count = jdbcTemplate.queryForObject(sql, Long.class, projectId);
        return count == null ? 0 : count;
    }

    private boolean existsTable(String tableName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM information_schema.TABLES WHERE TABLE_SCHEMA = (SELECT DATABASE()) AND TABLE_NAME = ?",
                Integer.class, tableName);
        return count != null && count > 0;
    }

    private boolean existsColumn(String tableName, String columnName) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = (SELECT DATABASE()) AND TABLE_NAME = ? AND COLUMN_NAME = ?",
                Integer.class, tableName, columnName);
        return count != null && count > 0;
    }

}
