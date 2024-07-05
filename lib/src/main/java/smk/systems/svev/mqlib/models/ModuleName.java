package smk.systems.svev.mqlib.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import javax.swing.plaf.ListUI;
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
     */
    public ModuleName(ArrayList<String> moduleNameList){
        this.set(moduleNameList);
    }

    public ModuleName(List<String> moduleNameList){
        this.set(moduleNameList);
    }

    /**
     * Create with single element list
     */
    public ModuleName(String name){
        this.set(name);
    }

    /**
     * Set emty list
     */
    public void set() {
        this.shifted = new ArrayList<>();
    }

    public void set(List<String> list){
        set();
        this.shifted.addAll(list);
    }

    /**
     * Set ArrayList<String> list
     */
    public void set(ArrayList<String> moduleNameList){
        this.shifted = moduleNameList;
    }

    /**
     * Set by String[] list
     */
    public void set(String[] moduleNames){
        this.set((ArrayList<String>) Arrays.stream(moduleNames).toList());
    }
    /**
     * Set single element list
     */
    public void set(String name){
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
