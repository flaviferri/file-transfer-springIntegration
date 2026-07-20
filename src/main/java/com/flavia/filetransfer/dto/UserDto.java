package com.flavia.filetransfer.dto;

public class UserDto {
    private String name;
    private int age;
    private String city;

    public UserDto(String name, int age, String city){
        this.name = name;
        this.age = age;
        this.city = city;
    }

    @Override
    public String toString() {
        return "UserDTO{" +
                "name='" + name + '\'' +
                ", age=" + age +
                ", city='" + city + '\'' +
                '}';
    }
}
