package com.pharmacy.common;
import java.util.List;
import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;
        
public class FileRepository implements Repository {
  
  private DataFile path = null;
  private File file;
  
  public FileRepository() {}
  
  public FileRepository(DataFile path) {
    checkPath(path);
    file = new File("data/" + path + ".txt");
    try {
      if (file.createNewFile()) {
        System.out.println("File created!");
      } 
      else {
        System.out.println("File already exists!");
      }
    } 
    catch (IOException e) {
      System.out.println("An error occurred.");
    }
  }
  
  @Override
  public void changePath(DataFile path) {
    checkPath(path);
    file = new File("data/" + path + ".txt");
    try {
      if (file.createNewFile()) {
        System.out.println("File created!");
      } 
      else {
        System.out.println("File already exists!");
      }
    } 
    catch (IOException e) {
      System.out.println("An error occurred.");
    }
  }
 
  @Override
  public void save(String record) {
    checkPath(path);
    try (FileWriter fw = new FileWriter(file, true)){
      PrintWriter pr = new PrintWriter(fw, true);
      pr.println(record);
    }
    catch (Exception e) {
      System.out.println("");
    }
  }

  @Override
  public List<String> findAll(){
    checkPath(path);
    List<String> records = new ArrayList<>();
    try (Scanner sc = new Scanner(file)) {
      while (sc.hasNextLine()) {
        records.add(sc.nextLine());
      }
    }
    catch (IOException e) {
      System.out.println("");
    }
    return records;
  }

  @Override
  public String findById(String id){
    checkPath(path);
    String record = null;
    try (Scanner sc = new Scanner(file)) {
      while (sc.hasNextLine()) {
        String currentRecord = sc.nextLine();
        if (currentRecord.split("\\|")[0].compareTo(id) == 0) {
          record = currentRecord;
          break;
        }
      }
    }
    catch (IOException e) {
      System.out.println("");
    }
    return record;
  }
  
  @Override
  public boolean delete(String id){
    checkPath(path);
    File tempFile = new File("data/" + path + "Temp.txt");
    try {
      if (tempFile.createNewFile()) {
        System.out.println("tempFile created!");
      } 
      else {
        tempFile.delete();
        tempFile.createNewFile();
      }
    }
    catch (IOException e) {
      System.out.println("An error occurred.");
      return false;
    }
    try (Scanner sc = new Scanner(file);
         FileWriter fw = new FileWriter(tempFile, true);
         PrintWriter pr = new PrintWriter(fw, true)
        ) {
      
      while (sc.hasNextLine()) {
        String line = sc.nextLine();
        if (line.strip().split("\\|")[0].compareTo(id) == 0) continue;
        pr.println(line.strip());
      }
    }
    catch (IOException e) {
      System.out.println("");
      return false;
    }
    return file.delete() && tempFile.renameTo(file);
  }

  @Override
  public boolean update(String id, String newRecord){
    checkPath(path);
    File tempFile = new File("data/" + path + "Temp.txt");
    try {
      if (tempFile.createNewFile()) {
        System.out.println("tempFile created!");
      } 
      else {
        tempFile.delete();
        tempFile.createNewFile();
      }
    }
    catch (IOException e) {
      System.out.println("An error occurred.");
      return false;
    }
    try (Scanner sc = new Scanner(file);
         FileWriter fw = new FileWriter(tempFile, true);
         PrintWriter pr = new PrintWriter(fw, true)
        ) {
      
      while (sc.hasNextLine()) {
        String line = sc.nextLine();
        if (line.strip().split("\\|")[0].compareTo(id) == 0) {
          pr.println(newRecord.strip());
          continue;
        }
        pr.println(line.strip());
      }
    }
    catch (IOException e) {
      System.out.println("");
      return false;
    }
    return file.delete() && tempFile.renameTo(file);
  }
  
  private void checkPath(DataFile path) {
    if (path == null) {
      throw new IllegalArgumentException("");
    }
    this.path = path;
  }
}
