package com.example.plant_care;

import java.util.ArrayList;

public class ListItem {
    private String common_name;
    private String Image_Url;
    private String Description;
    private String height;
    private String science;
    private String water;
    private String light;
    private String humid;
    private ArrayList<String> short_desc;
    private ArrayList<String> Category;


    public ListItem(String common_name, String Image_Url, String Description, ArrayList<String> short_desc, String science, String water, String light, String humid ,String height, ArrayList<String> Category) {

        this.common_name = common_name;
        this.Image_Url = Image_Url;
        this.Description = Description;
        this.Category = Category;
        this.short_desc = short_desc;
        this.light = light;
        this.water = water;
        this.humid = humid;
        this.science = science;
        this.height = height;
    }

    public ArrayList<String> getCategory() {
        return Category;
    }
    public String getcommon_name() {
        return common_name;
    }

    public String getImage_Url() {
        return Image_Url;
    }

    public String getDescription() {
        return Description;
    }

    public ArrayList<String> getShort_desc() {
        return short_desc;
    }

    public String getHumid() {
        return humid;
    }

    public String getLight() {
        return light;
    }

    public String getWater() {
        return water;
    }

    public String getScience() {
        return science;
    }

    public String getHeight() {
        return height;
    }
}