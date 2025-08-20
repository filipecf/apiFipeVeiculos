package br.com.fcf.ConsultaVeiculos.principal;

import br.com.fcf.ConsultaVeiculos.model.Dados;
import br.com.fcf.ConsultaVeiculos.model.Modelos;
import br.com.fcf.ConsultaVeiculos.model.Veiculo;
import br.com.fcf.ConsultaVeiculos.service.ConsumoApi;
import br.com.fcf.ConsultaVeiculos.service.ConverteDados;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import java.util.Date;

public class Principal {
    private Scanner leitura = new Scanner(System.in);
    private final String URL_BASE = "https://parallelum.com.br/fipe/api/v1/";
    private ConsumoApi consumo = new ConsumoApi();
    private ConverteDados conversor = new ConverteDados();

    public void exibeMenu() {
        var menu = """
                *** Menu de Opções ***
                01 - Carro
                02 - Moto
                03 - Caminhão
                
                Digite o número ou nome da sua opção: 
                """;
        System.out.println(menu);
        String endereco="";
        var opcao = leitura.nextLine();
        if (opcao.toLowerCase().contains("car") || opcao.equals("01") || opcao.equals("1")) {
            endereco = URL_BASE + "carros/marcas";
        } else
        if (opcao.toLowerCase().contains("mot") || opcao.equals("02") || opcao.equals("2")) {
            endereco = URL_BASE + "motos/marcas";
        } else
        if (opcao.toLowerCase().contains("cam") || opcao.equals("03") || opcao.equals("3")) {
            endereco = URL_BASE + "caminhoes/marcas";
        }

        var json = consumo.obterDados(endereco);
        System.out.println(json);
        var marcas = conversor.obterLista(json, Dados.class);

        marcas.stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.println("Digite o código da marca: ");
        var codigoMarca = leitura.nextLine();

        endereco += "/" + codigoMarca + "/modelos";

        json = consumo.obterDados(endereco);
        var modeloLista = conversor.obterDados(json, Modelos.class);

        System.out.println("\nModelos dessa marca: ");
        modeloLista.modelos().stream()
                .sorted(Comparator.comparing(Dados::codigo))
                .forEach(System.out::println);

        System.out.println("\nPesquisa por nome: ");
        var nomeVeiculo = leitura.nextLine();

        List<Dados> modelosFiltrados = modeloLista.modelos().stream()
                .filter(m -> m.nome().toLowerCase().contains(nomeVeiculo.toLowerCase()))
                .collect(Collectors.toList());

        System.out.println("\nModelos Filtrados: ");
        modelosFiltrados.forEach(System.out::println);

        System.out.println("Informe o código do modelo: ");
        var codigoModelo = leitura.nextLine();

        endereco += "/" + codigoModelo + "/anos";
        json = consumo.obterDados(endereco);

        System.out.println("\n"+endereco+"\n");

        List<Dados> anos = conversor.obterLista(json,Dados.class);

        List<Veiculo> veiculos = new ArrayList<>();
        for (int i = 0; i < anos.size(); i++) {
            var enderecoAnos = endereco + "/" + anos.get(i).codigo();
            json = consumo.obterDados(enderecoAnos);
            Veiculo veiculo = conversor.obterDados(json,Veiculo.class);
            veiculos.add(veiculo);
        }

//        Date dt = new Date();
//        int year = dt.getYear();
//        int current_Year = year + 1900;

        System.out.println("\nTodos os veículos encontrados: ");
        //veiculos.forEach(v-> v.ano()>current_Year ? "Zero KM" : System.out.println(v.ano()));
        veiculos.forEach(System.out::println);





    }
}