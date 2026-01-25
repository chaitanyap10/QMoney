
package com.crio.warmup.stock;


import com.crio.warmup.stock.dto.*;
import com.crio.warmup.stock.log.UncaughtExceptionHandler;
import com.crio.warmup.stock.portfolio.PortfolioManager;
import com.crio.warmup.stock.portfolio.PortfolioManagerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.sound.sampled.Port;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.web.client.RestTemplate;
import java.util.*;


public class PortfolioManagerApplication {
  
 
 public static List<String> mainReadFile(String[] args) throws IOException, URISyntaxException {

    
    String file = args[0];
    String contents = readTradesJson(file);
    ObjectMapper om = getObjectMapper();
    PortfolioTrade[] portTrades = om.readValue(contents, PortfolioTrade[].class); 
    
    ArrayList<String> extractedSymbols = new ArrayList<>();

    for(int i=0;i< portTrades.length;i++){
      extractedSymbols.add(portTrades[i].getSymbol());
    }

    return extractedSymbols;

  }


private static void printJsonObject(Object object) throws IOException {
    Logger logger = Logger.getLogger(PortfolioManagerApplication.class.getCanonicalName());
    ObjectMapper mapper = new ObjectMapper();
    logger.info(mapper.writeValueAsString(object));
  }

  private static File resolveFileFromResources(String filename) throws URISyntaxException {
    
    return Paths.get(Thread.currentThread().getContextClassLoader().getResource(filename).toURI()).toFile();
  }

  private static ObjectMapper getObjectMapper() {
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());
    return objectMapper;
  }

  private static String readTradesJson(String filename) throws URISyntaxException, IOException{

    

    return new String(Files.readAllBytes(resolveFileFromResources(filename).toPath()));

  }

   
  
   private static final String key = "0009039d891377bba640a4d83c7281591525e6fc";
  public static List<String> mainReadQuotes(String[] args) throws IOException, URISyntaxException { 
  
    LocalDate endDate = LocalDate.parse(args[1]); 
    List<PortfolioTrade> trades = readTradesFromJson(args[0]);
  
    RestTemplate restTemplate = new RestTemplate();

    ArrayList<TotalReturnsDto> symbolAndClosePrice = new ArrayList<>();

     for(PortfolioTrade t : trades){

      if(t.getPurchaseDate().isAfter(endDate)){
        throw new RuntimeException("invalid date");
      }
      
      String url = prepareUrl(t, endDate, key); 
       
        TiingoCandle[] candlesArray = restTemplate.getForObject(url,TiingoCandle[].class);
        
        if(candlesArray != null && candlesArray.length > 0){
          symbolAndClosePrice.add(new TotalReturnsDto(t.getSymbol(),candlesArray[candlesArray.length-1].getClose()));
        }
          } //sorting
         
          Collections.sort(symbolAndClosePrice,new Comparator<TotalReturnsDto>(){

            public int compare(TotalReturnsDto t1, TotalReturnsDto t2){

              return Double.compare(t1.getClosingPrice(), t2.getClosingPrice());


            }

          });

          // symbols in sorted order
          ArrayList<String> sortedSymByPrice = new ArrayList<>();
          for(TotalReturnsDto ele : symbolAndClosePrice){
            sortedSymByPrice.add(ele.getSymbol());
          }

          return sortedSymByPrice;
            
            }

  


  public static List<String> debugOutputs() {

     String valueOfArgument0 = "trades.json";
     String resultOfResolveFilePathArgs0 = "/home/crio-user/workspace/chaitanyapichikala1005-ME_QMONEY_V2/qmoney/bin/main/trades.json";
     String toStringOfObjectMapper = "com.fasterxml.jackson.databind.ObjectMapper@6150c3ec";
     String functionNameFromTestFileInStackTrace = "mainReadFile";
     String lineNumberFromTestFileInStackTrace = "29";


    return Arrays.asList(new String[]{valueOfArgument0, resultOfResolveFilePathArgs0,
        toStringOfObjectMapper, functionNameFromTestFileInStackTrace,
        lineNumberFromTestFileInStackTrace});
  }


  

  public static List<PortfolioTrade> readTradesFromJson(String filename) throws IOException, URISyntaxException {
    String json =  new String(Files.readAllBytes(resolveFileFromResources(filename).toPath()));
    ObjectMapper objectMapper = getObjectMapper();

    PortfolioTrade[] trades = objectMapper.readValue(json, PortfolioTrade[].class);

    return Arrays.asList(trades);
  }


  // TODO:
  //  Build the Url using given parameters and use this function in your code to cann the API.
  public static String prepareUrl(PortfolioTrade trade, LocalDate endDate, String token) {
    
     String symbol = trade.getSymbol();
     String url = "https://api.tiingo.com/tiingo/daily/"+symbol+"/prices?startDate=" +trade.getPurchaseDate().toString() +"&endDate=" + endDate.toString() + "&token=" + token;
     return url;

  }
  
   public static Double getOpeningPriceOnStartDate(List<Candle> candles) {
     return candles.get(0).getOpen();
  }


  public static Double getClosingPriceOnEndDate(List<Candle> candles) {

     return candles.get(candles.size()-1).getClose();
  }


  public static List<Candle> fetchCandles(PortfolioTrade trade, LocalDate endDate, String token) {
    RestTemplate restTemplate = new RestTemplate();
    String url = prepareUrl(trade, endDate, key); 
    TiingoCandle[] candlesArray = restTemplate.getForObject(url,TiingoCandle[].class);

    return Arrays.asList(candlesArray);
}

  public static List<AnnualizedReturn> mainCalculateSingleReturn(String[] args)throws IOException, URISyntaxException 
  {

    LocalDate endDate = LocalDate.parse(args[1]);
    List<PortfolioTrade> trades = readTradesFromJson(args[0]);
    List<AnnualizedReturn> annualizedReturns = new ArrayList<>();

    for(PortfolioTrade trade : trades)
    {
      List<Candle> candles = fetchCandles(trade, endDate, getToken());
      if(candles != null && candles.size() !=0)
      {
      Double buyPrice = getOpeningPriceOnStartDate(candles);
      Double sellPrice = getClosingPriceOnEndDate(candles);
      AnnualizedReturn a = calculateAnnualizedReturns(endDate, trade, buyPrice, sellPrice);
      annualizedReturns.add(a);
      }
    }

    Collections.sort(annualizedReturns, new Comparator<AnnualizedReturn>()
    {
      public int compare(AnnualizedReturn a1, AnnualizedReturn a2)
      {
        return a2.getAnnualizedReturn().compareTo(a1.getAnnualizedReturn());
      }
           
          
    });
    return annualizedReturns;

     
  }
 public static AnnualizedReturn calculateAnnualizedReturns(LocalDate endDate,PortfolioTrade trade, Double buyPrice, Double sellPrice) 
  {

    Double totalReturns = (sellPrice-buyPrice)/buyPrice;
    LocalDate startDate = trade.getPurchaseDate();
    long totalDays = ChronoUnit.DAYS.between(startDate, endDate);

    if(totalDays <=0)
    {
      return new AnnualizedReturn(trade.getSymbol(), 0.0, totalReturns);
    }
      
    Double years = (double) (totalDays/365.0) ;
    Double annualizedReturn =  Math.pow(1+totalReturns, 1/years) -1;
    return new AnnualizedReturn(trade.getSymbol(), annualizedReturn, totalReturns);
  }



  // TODO: CRIO_TASK_MODULE_REFACTOR
  //  Once you are done with the implementation inside PortfolioManagerImpl and
  //  PortfolioManagerFactory, create PortfolioManager using PortfolioManagerFactory.
  //  Refer to the code from previous modules to get the List<PortfolioTrades> and endDate, and
  //  call the newly implemented method in PortfolioManager to calculate the annualized returns.

  // Note:
  // Remember to confirm that you are getting same results for annualized returns as in Module 3.

  public static List<AnnualizedReturn> mainCalculateReturnsAfterRefactor(String[] args)
      throws Exception {
       String file = args[0];
       LocalDate endDate = LocalDate.parse(args[1]);
       List<PortfolioTrade> trades  = readTradesFromJson(file);
      RestTemplate restTemplate = new RestTemplate();
      PortfolioManager portfolioManager = PortfolioManagerFactory.getPortfolioManager(restTemplate);
      return portfolioManager.calculateAnnualizedReturn(trades, endDate);


  }

 

  private static String readFileAsString(String file) {
    return null;
  }

  public static String getToken() {
    return key;
  }

  public static void main(String[] args) throws Exception {
    Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionHandler());
    ThreadContext.put("runId", UUID.randomUUID().toString());

    printJsonObject(mainReadFile(args));
    printJsonObject(mainReadQuotes(args));
    printJsonObject(mainCalculateSingleReturn(args));
    printJsonObject(mainCalculateReturnsAfterRefactor(args));

  }

  
}

