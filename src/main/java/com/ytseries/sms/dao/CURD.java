package com.ytseries.sms.dao;

import java.util.List;
import java.util.Optional;

public interface CURD <E ,ID>{
     E save (E entity);
     E findById (ID id);
     boolean exitsById (ID id);
     void deleteById(ID id);
     List<E> findAll();
}
