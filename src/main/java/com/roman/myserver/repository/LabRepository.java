package com.roman.myserver.repository;

import com.roman.myserver.entity.Lab;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor

@Repository
public class LabRepository {
    final Map<Long, Lab> labs = new HashMap();
    private long nextId = 1;

    public Lab save(Lab lab){
        if(lab.getId() == null){
            lab.setId(nextId++);
        }
        labs.put(lab.getId(), lab);
        return lab;
    }

    public Optional<Lab> findById(long id){
        Optional<Lab> lab = Optional.ofNullable(labs.get(id));
        return lab;
    }
    public Map<Long, Lab> findAll(){
        return labs;
    }
    public void deleteLab(long id){
        labs.remove(id);
    }
}
