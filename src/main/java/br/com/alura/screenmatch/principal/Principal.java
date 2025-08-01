package br.com.alura.screenmatch.principal;

import br.com.alura.screenmatch.models.*;
import br.com.alura.screenmatch.service.ConsumoAPI;
import br.com.alura.screenmatch.service.ConverteDados;
import br.com.alura.screenmatch.models.DadosTemporada;

import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class Principal {
private Scanner  leitura = new Scanner(System.in);
private final String ENDERECO = "http://www.omdbapi.com/?t=";
private final String API_KEY = "&apikey=c161499";
private ConsumoAPI consumo = new ConsumoAPI();
private ConverteDados conversor = new ConverteDados();


    public void exibeMenu(){
        System.out.println("Digite a nome da série:");
        var serie = leitura.nextLine();
        try {
            serie = URLEncoder.encode(serie, "UTF-8");
            var json =consumo.obterDados(ENDERECO+serie+API_KEY);
            DadosSerie dados = conversor.obterDados(json, DadosSerie.class);
            System.out.println(dados);

            List<DadosTemporada> temporadas = new ArrayList<>();
            for (int i = 1; i<= dados.totalTemporadas(); i++){
                json = consumo.obterDados(ENDERECO+serie+"&season="+i+API_KEY);
                DadosTemporada dadosTemporada = conversor.obterDados(json, DadosTemporada.class) ;
                temporadas.add(dadosTemporada);
            }
            temporadas.forEach(System.out::println);

//            temporadas.forEach(t -> t.episodios().
//                    forEach(e -> System.out.println(e.titulo())));

            List <DadosEpisodio> dadosEpisodios = temporadas.stream().
                    flatMap(t ->t.episodios().stream()).
                    collect(Collectors.toList());

//            System.out.println("Top 5 episódios");
//            dadosEpisodios.stream()
//                    .filter(e -> !e.avaliacao().equalsIgnoreCase("N/A"))
//                    .sorted(Comparator.comparing(DadosEpisodio::avaliacao).reversed())
//                    .limit(5)
//                    .forEach(System.out::println);
////
            List <Episodio> episodios = temporadas.stream().
                    flatMap(t ->t.episodios().stream()
                    .map(d-> new Episodio(t.numeroTemporada(),d)))
                    .collect(Collectors.toList());
//
//            episodios.forEach(System.out::println);
//
//            System.out.println("Qual ano deseja filtrar a série? ");
//            var ano = leitura.nextInt();
//            leitura.nextLine();
//
//            LocalDate dataBusca = LocalDate.of(ano,1 ,1);
//            DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//
//            episodios.stream()
//                    .filter(e -> e.getDataLancamento() != null && e.getDataLancamento().isAfter(dataBusca))
//                    .forEach(e -> System.out.println(
//                            "Temporada: " + e.getTemporada()+
//                                    " Episódio: " + e.getTitulo() +
//                                    " Data Lançamento: " + e.getDataLancamento().format(formatador)
//                    ));
//
//            System.out.println("Digite o trecho do título do episódio que deseja buscar:");
//
//            var trechoTitulo = leitura.nextLine();
//            Optional<Episodio> episodioBuscado = episodios.stream()
//                    .filter(e -> e.getTitulo().toUpperCase().contains(trechoTitulo.toUpperCase()))
//                    .findFirst();
//
//            if (episodioBuscado.isPresent()){
//                System.out.println("Episódio encontrado");
//                System.out.println("Temporada: "+episodioBuscado.get().getTemporada());
//                System.out.println("Título do episódio: "+ episodioBuscado.get().getTitulo());
//            }else System.out.println("Não foi possível encontrar o episódio :(");

            Map <Integer, Double> avaliacaoPorTemporada = episodios.stream()
                    .filter(e -> e.getAvaliacao() > 0.0)
                    .collect(Collectors.groupingBy(Episodio::getTemporada,
                            Collectors.averagingDouble(Episodio::getAvaliacao)));

            System.out.println(avaliacaoPorTemporada);

            DoubleSummaryStatistics est = episodios.stream()
                    .filter(e -> e.getAvaliacao() > 0.0)
                    .collect(Collectors.summarizingDouble(Episodio::getAvaliacao));

            System.out.println("Total de episódios avaliados: " + est.getCount());
            System.out.println("Média de avaliação: " + est.getAverage());
            System.out.println("Melhor avaliação: " + est.getMax());
            System.out.println("Pior avaliação: " + est.getMin());

        } catch (Exception e) {
            System.out.println("Não foi possível realizar a busca! Erro: " + e.getMessage());
        }
    }
}
