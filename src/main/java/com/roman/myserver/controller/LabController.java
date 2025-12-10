package com.roman.myserver.controller;

import com.roman.myserver.dto.LabRequest;
import com.roman.myserver.entity.Lab;
import com.roman.myserver.service.LabService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/labs")
@RequiredArgsConstructor
public class LabController {
    final LabService labService;

    @GetMapping
    public Collection<Lab> getAllLabs(){
        return labService.getLabs();
    }

    @GetMapping("/{labId}")
    public Lab getLabById(@PathVariable long labId){
        return labService.getLabById(labId);
    }
    @GetMapping("/grades")
    public String getGradesInfo(){
        return labService.printGrades();
    }
    @PostMapping
    public Lab createLab(@Valid @RequestBody LabRequest request){
        return labService.createLab(request);
    }

    @PatchMapping("/{labId}/tasks/{taskId}")
    public Lab addTask(@PathVariable long labId,
                       @PathVariable long taskId){
        return labService.addTask(labId, taskId);
    }
    @PatchMapping("/{labId}")
    public Lab updateLab(@Valid @RequestBody LabRequest request,
                         @PathVariable long labId){
        return labService.updateLab(request, labId);
    }
    @PutMapping("/{labId}")
    public Lab absoluteUpdateLab(@Valid @RequestBody LabRequest request,
                                 @PathVariable long labId){
        return labService.absoluteUpdateLab(request, labId);
    }
    @DeleteMapping("/{labId}")
    public ResponseEntity<String> deleteLab(@PathVariable long labId){
        labService.deleteLab(labId);
        return ResponseEntity.ok("Lab with id: " + labId + " deleted");
    }

}
