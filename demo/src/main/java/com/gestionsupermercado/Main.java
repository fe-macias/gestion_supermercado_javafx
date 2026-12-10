package com.gestionsupermercado;

import com.gestionsupermercado.repository.MovimientoRepository;
import com.gestionsupermercado.view.VistaPrincipal;
import com.gestionsupermercado.controller.MovimientoController;
import com.gestionsupermercado.dao.MovimientoInventarioDAO;

import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class Main extends Application{
    @Override
    public void start(Stage stage) {
        VistaPrincipal vista = new VistaPrincipal();
        MovimientoRepository repo = new MovimientoRepository(new MovimientoInventarioDAO());
        new MovimientoController(vista, repo);
        stage.setTitle("Gestion de inventario - Almacen");
        stage.setScene(new Scene(vista.getRaiz(), 1100, 600));
        stage.show();
    }
    public static void main(String[] args) { launch(args); }

  
}