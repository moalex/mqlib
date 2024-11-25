package ru.smk_systems.svev.mqlib.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.*;


/**
 * Modules names list
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class ModuleName {
    @JsonProperty("shiftedData")
    private ArrayList<String> shifted;

    /**
     * Create container with emty list
     */
    public ModuleName(){
        this.set();
    }

    /**
     * Create container by ArrayList<String> list
     * @param moduleNameList
     */
    public ModuleName(ArrayList<String> moduleNameList){
        this.set(moduleNameList);
    }

    /**
     * Create container by List<String>
     * @param moduleNameList
     */
    public ModuleName(List<String> moduleNameList){
        this.set(moduleNameList);
    }

    /**
     * Create with single element list
     * @param name module name
     */
    public ModuleName(String name){
        this.set(name);
    }

    /**
     * Set emty list
     */
    protected void set() {
        this.shifted = new ArrayList<>();
    }

    protected void set(List<String> list){
        set();
        this.shifted.addAll(list);
    }

    /**
     * Set ArrayList<String> list
     */
    protected void set(ArrayList<String> moduleNameList){
        this.shifted = moduleNameList;
    }

    /**
     * Set by String[] list
     */
    protected void set(String[] moduleNames){
        this.set((ArrayList<String>) Arrays.stream(moduleNames).toList());
    }
    /**
     * Set single element list
     */
    protected void set(String name){
        this.set();
        shifted.add(name);
    }

    /**
     * Append single element to list
     */
    public void append(String name){
        this.shifted.add(name);
    }

    public void prepend(String name){
        LinkedList<String> linkedList = new LinkedList<>(shifted.stream().toList());
        linkedList.addFirst(name);
        set();
        shifted.addAll(linkedList);
    }
    /**
     * Get all elements from list
     */
    public ArrayList<String> get(){
        return shifted;
    }

    /**
     * Get element from list by id
     */
    public String get(Integer id){
        return shifted.get(id);
    }

    /**
     * Get fisrt element from list
     */
    public String getFirst(){
        if (shifted.isEmpty()){
            return null;
        }
        return get(0);
    }

    /**
     * Get last element from list
     */
    public String getLast(){
        if (shifted.isEmpty()){
            return null;
        }
        return get(size() - 1);
    }

    /**
     * Get & remove first element from list
     */
    public String shift(){
        if (shifted.isEmpty()){
            return null;
        }
        String name = shifted.get(0);
        shifted.remove(0);

        return name;
    }


    /**
     * Get size of list
     */
    public Integer length(){
        return size();
    }

    /**
     * Get size of list
     */
    public Integer size(){
        return shifted.size();
    }
}
