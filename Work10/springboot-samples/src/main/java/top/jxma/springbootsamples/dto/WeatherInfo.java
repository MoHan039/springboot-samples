package top.jxma.springbootsamples.dto;

public class WeatherInfo {
    
    private String cityName;
    private String weatherText;
    private String temperature;
    private String humidity;
    private String windDir;
    private String updateTime;

    public WeatherInfo() {
        this.cityName = "未知城市";
        this.weatherText = "未知";
        this.temperature = "--";
        this.humidity = "--";
        this.windDir = "未知";
        this.updateTime = "未知时间";
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = (cityName != null && !cityName.isEmpty()) ? cityName : "未知城市";
    }

    public String getWeatherText() {
        return weatherText;
    }

    public void setWeatherText(String weatherText) {
        this.weatherText = (weatherText != null && !weatherText.isEmpty()) ? weatherText : "未知";
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = (temperature != null && !temperature.isEmpty()) ? temperature : "--";
    }

    public String getHumidity() {
        return humidity;
    }

    public void setHumidity(String humidity) {
        this.humidity = (humidity != null && !humidity.isEmpty()) ? humidity : "--";
    }

    public String getWindDir() {
        return windDir;
    }

    public void setWindDir(String windDir) {
        this.windDir = (windDir != null && !windDir.isEmpty()) ? windDir : "未知";
    }

    public String getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(String updateTime) {
        this.updateTime = (updateTime != null && !updateTime.isEmpty()) ? updateTime : "未知时间";
    }

    @Override
    public String toString() {
        return "WeatherInfo{" +
                "cityName='" + cityName + '\'' +
                ", weatherText='" + weatherText + '\'' +
                ", temperature='" + temperature + '\'' +
                ", humidity='" + humidity + '\'' +
                ", windDir='" + windDir + '\'' +
                ", updateTime='" + updateTime + '\'' +
                '}';
    }
}
