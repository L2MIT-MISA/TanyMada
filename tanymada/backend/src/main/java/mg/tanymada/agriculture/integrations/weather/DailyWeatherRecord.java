
package mg.tanymada.agriculture.integrations.weather;

import java.time.LocalDate;

public class DailyWeatherRecord {

    private LocalDate date;
    private Double temperatureMoyenne;
    private Double precipitation;
    private Double evapotranspiration;
    private Double humiditeSol;

    public DailyWeatherRecord() {
    }

    public DailyWeatherRecord(
            LocalDate date,
            Double temperatureMoyenne,
            Double precipitation,
            Double evapotranspiration,
            Double humiditeSol) {

        this.date = date;
        this.temperatureMoyenne = temperatureMoyenne;
        this.precipitation = precipitation;
        this.evapotranspiration = evapotranspiration;
        this.humiditeSol = humiditeSol;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Double getTemperatureMoyenne() {
        return temperatureMoyenne;
    }

    public void setTemperatureMoyenne(Double temperatureMoyenne) {
        this.temperatureMoyenne = temperatureMoyenne;
    }

    public Double getPrecipitation() {
        return precipitation;
    }

    public void setPrecipitation(Double precipitation) {
        this.precipitation = precipitation;
    }

    public Double getEvapotranspiration() {
        return evapotranspiration;
    }

    public void setEvapotranspiration(Double evapotranspiration) {
        this.evapotranspiration = evapotranspiration;
    }

    public Double getHumiditeSol() {
        return humiditeSol;
    }

    public void setHumiditeSol(Double humiditeSol) {
        this.humiditeSol = humiditeSol;
    }
}
