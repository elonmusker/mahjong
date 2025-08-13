package com.ddm.common.proto.c2s.cclass;

public class Player {
    
    public static class ShortPlayer{
    	public long pid;
    	public long accountID;//accountID
        public String name;
        public String iconUrl;
        public int icon = 0;
        public int sex = 0;
    }
    

    public static class Property {
        public Property(String name, int value) {
            this.name = name;
            this.value = value;
        }

        public String name;
        public int value;
    }
    
    public static class PropertyLong {
        public PropertyLong(String name, long value) {
            this.name = name;
            this.value = value;
        }

        public String name;
        public long value;
    }

}
