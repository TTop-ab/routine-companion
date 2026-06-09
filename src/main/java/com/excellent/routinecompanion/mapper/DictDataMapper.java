package com.excellent.routinecompanion.mapper;

import com.excellent.routinecompanion.entity.DictData;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface DictDataMapper {
    List<DictData> selectDictList(@Param("code") String code,
                                  @Param("name") String name,
                                  @Param("typeCode") String typeCode);
    int insertDict(DictData dictData);
    int updateDict(DictData dictData);
    int deleteDictBatch(@Param("codeList") List<String> codeList);
}
