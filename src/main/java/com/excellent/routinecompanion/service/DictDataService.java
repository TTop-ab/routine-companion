package com.excellent.routinecompanion.service;
import com.excellent.routinecompanion.bean.PageResult;
import com.excellent.routinecompanion.entity.DictData;
import java.util.List;
import java.util.Map;

public interface DictDataService {
    PageResult<DictData> getDictList(String code, String name, String typeCode, Integer pageNum, Integer pageSize);
    int addDict(DictData dictData);
    int updateDict(DictData dictData);
    int deleteDict(List<String> codeList);
    
    // 根据类型码获取字典选项
    List<Map<String, String>> getOptionsByTypeCode(String typeCode);
}