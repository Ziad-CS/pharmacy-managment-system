package com.pharmacy.common;

import java.util.List;

public interface Repository {
    // to change the path you save on it 
    // Files path For All project Data/{the name of your pack file}.txt
    public void changePath(DataFile path);
    // Add new line
    public void save(String record);
    
    // Read all File
    public List<String> findAll();
    
    // Search for record by id
    public String findById(String id);
    
    // update record by id and 
    public boolean update(String id, String newRecord);
    
    // delete record
    public boolean delete(String id);
    
    // Files path For All project Data/{the name of your pack file}.txt
}
