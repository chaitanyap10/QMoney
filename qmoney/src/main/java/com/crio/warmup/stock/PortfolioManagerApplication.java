
package com.crio.warmup.stock;


import com.crio.warmup.stock.dto.*;
import com.crio.warmup.stock.log.UncaughtExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.type.CollectionType;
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
import org.apache.logging.log4j.ThreadContext;
import org.springframework.cglib.core.Local;
import org.springframework.web.client.RestTemplate;
import java.util.*;
import org.springframework.web.client.RestTemplate;


public class PortfolioManagerApplication {
  
  
  
  // TODO: CRIO_TASK_MODULE_CALCULATIONS
  //  Now that you have the list of PortfolioTrade and their data, calculate annualized returns
  //  for the stocks provided in the Json.
  //  Use the function you just wrote #calculateAnnualizedReturns.
  //  Return the list of AnnualizedReturns sorted by annualizedReturns in descending order.

  
 
  // TODO: CRIO_TASK_MODULE_JSON_PARSING
  //  Task:
  //       - Read the json file provided in the argument[0], The file is available in the classpath.
  //       - Go through all of the trades in the given file,
  //       - Prepare the list of all symbols a portfolio has.
  //       - if "trades.json" has trades like
  //         [{ "symbol": "MSFT"}, { "symbol": "AAPL"}, { "symbol": "GOOGL"}]
  //         Then you should return ["MSFT", "AAPL", "GOOGL"]
  //  Hints:
  //    1. Go through two functions provided - #resolveFileFromResources() and #getObjectMapper
  //       Check if they are of any help to you.
  //    2. Return the list of all symbols in the same order as provided in json.

  //  Note:
  //  1. There can be few unused imports, you will need to fix them to make the build pass.
  //  2. You can use "./gradlew build" to check if your code builds successfully.


  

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


    //  return Collections.emptyList();
  }

  // Note:
  // 1. You may need to copy relevant code from #mainReadQuotes to parse the Json.
  // 2. Remember to get the latest quotes from Tiingo API.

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

   // TODO: CRIO_TASK_MODULE_REST_API
  //  Find out the closing price of each stock on the end_date and return the list
  //  of all symbols in ascending order by its close value on end date.

  // Note:
  // 1. You may have to register on Tiingo to get the api_token.
  // 2. Look at args parameter and the module instructions carefully.
  // 2. You can copy relevant code from #mainReadFile to parse the Json.
  // 3. Use RestTemplate#getForObject in order to call the API,
  //    and deserialize the results in List<Candle>

  // Note:
  // Remember to confirm that you are getting same results for annualized returns as in Module 3.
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

  
  // TODO: CRIO_TASK_MODULE_JSON_PARSING
  //  Follow the instructions provided in the task documentation and fill up the correct values for
  //  the variables provided. First value is provided for your reference.
  //  A. Put a breakpoint on the first line inside mainReadFile() which says
  //    return Collections.emptyList();
  //  B. Then Debug the test #mainReadFile provided in PortfoliomanagerApplicationTest.java
  //  following the instructions to run the test.
  //  Once you are able to run the test, perform following tasks and record the output as a
  //  String in the function below.
  //  Use this link to see how to evaluate expressions -
  //  https://code.visualstudio.com/docs/editor/debugging#_data-inspection
  //  1. evaluate the value of "args[0]" and set the value
  //     to the variable named valueOfArgument0 (This is implemented for your reference.)
  //  2. In the same window, evaluate the value of expression below and set it
  //  to resultOfResolveFilePathArgs0
  //     expression ==> resolveFileFromResources(args[0])
  //  3. In the same window, evaluate the value of expression below and set it
  //  to toStringOfObjectMapper.
  //  You might see some garbage numbers in the output. Dont worry, its expected.
  //    expression ==> getObjectMapper().toString()
  //  4. Now Go to the debug window and open stack trace. Put the name of the function you see at
  //  second place from top to variable functionNameFromTestFileInStackTrace
  //  5. In the same window, you will see the line number of the function in the stack trace window.
  //  assign the same to lineNumberFromTestFileInStackTrace
  //  Once you are done with above, just run the corresponding test and
  //  make sure its working as expected. use below command to do the same.
  //  ./gradlew test --tests PortfolioManagerApplicationTest.testDebugValues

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


  

  // TODO:
  //  After refactor, make sure that the tests pass by using these two commands
  //  ./gradlew test --tests PortfolioManagerApplicationTest.readTradesFromJson
  //  ./gradlew test --tests PortfolioManagerApplicationTest.mainReadFile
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

  // public static List<AnnualizedReturn> mainCalculateReturnsAfterRefactor(String[] args)
  //     throws Exception {
  //      String file = args[0];
  //      LocalDate endDate = LocalDate.parse(args[1]);
  //      String contents = readFileAsString(file);
  //      ObjectMapper objectMapper = getObjectMapper();
  //     //  List<AnnualizedReturn> calculateAnnualizedReturn = portfolioManager.calculateAnnualizedReturn(Arrays.asList(portfolioTrades), endDate);
  //     List<AnnualizedReturn> calculateAnnualizedReturn = portfolioManager.calculateAnnualizedReturn(Arrays.asList(file), endDate);
      
  //     return calculateAnnualizedReturn;
  // }

 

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
    // printJsonObject(mainCalculateReturnsAfterRefactor(args));

  }

  
}

