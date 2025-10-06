package com.example.plant_care;

public class ListItem_2 {
        private String common_name_2;
        private String Image_Url_2;
        private String height;
        private String science;
        private String water;
        private String light;
        private String humid;
        private String Desc_2;;
        private String short_desc;

        private String Category;

        public ListItem_2(String common_name_2, String Image_Url_2,String Category, String Desc_2,  String short_desc, String light, String water, String humid, String science ,String height) {
            this.common_name_2 = common_name_2;
            this.Desc_2 = Desc_2;
            this.short_desc = short_desc;
            this.Category = Category;
            this.Image_Url_2 = Image_Url_2;
            this.science = science;
            this.water = water;
            this.light = light;
            this.humid = humid;
            this.height = height;

                    }

    public String getHumid() {
        return humid;
    }

    public String getHeight() {
        return height;
    }

    public String getScience() {
        return science;
    }

    public String getWater() {
        return water;
    }

    public String getLight() {
        return light;
    }

    public String getShort_desc() {
        return short_desc;
    }

    public String getCategory() {
        return Category;
    }

    public String getDesc_2() {
        return Desc_2;
    }

    public String getcommon_name_2() {

            return common_name_2;
        }

        public String getImage_Url_2() {
            return Image_Url_2;
        }
    }





