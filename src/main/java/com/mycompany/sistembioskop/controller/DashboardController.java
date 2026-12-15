package com.mycompany.sistembioskop.controller;

import com.mycompany.sistembioskop.model.Bioskop;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;

/** Controller host dashboard yang menerima konten tampilan. */
public class DashboardController {
    @FXML private StackPane contentHost;
    private Bioskop bioskop;

    /** Menyuntikkan Model bioskop ke controller dashboard.
     * @param bioskop model domain yang digunakan dashboard
     */
    public void setBioskop(Bioskop bioskop) {
        this.bioskop = bioskop;
    }

    /** Memasang node tampilan dashboard ke host FXML.
     * @param content node antarmuka yang akan ditampilkan
     */
    public void setContent(Node content) {
        contentHost.getChildren().setAll(content);
    }
}
