package com.aspirin;

import java.sql.*;
import java.util.Random;

class DatabaseWorker {
    private static boolean connectionState;
    private static Connection connection;
    private static Random rand = new Random();
    DatabaseWorker(String URL, String user, String password) {
        if (URL == null || user == null || password == null){
            throw new IllegalArgumentException();
        }
        connectionState = connectToDB(URL, user, password);
    }

    private boolean connectToDB(String URL, String user, String password){
        //noinspection finally
        try {
            //Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL,user,password);
        } catch (SQLException e) {
            Out.alert(0,"Database connection failed");
            e.printStackTrace();
            return false;
        }
        finally {
            Out.info(1,"Database succesfully connected");
            return true;
        }
    }

    private static ResultSet sendQuery(String query){
        if(!connectionState) {
            Out.alert(0,"Connection is not established yet");
            return null;
        }

        ResultSet resultSet = null;

        //noinspection finally
        try {
            Statement stmt = connection.createStatement();

            if (connection.isValid(5)){
                Out.info(4,"Query request " + query + " success");
            }

            resultSet = stmt.executeQuery(query);
            //Out.info(5, "Query result: " + resultSet.getString(0));

        } catch (SQLException e) {
            e.printStackTrace();
        }
        finally {
            return resultSet;
        }
    }
    private static void sendUpdate(String query){
        if(!connectionState) {
            Out.alert(0,"Connection is not established yet");
            return;
        }
        try {
            Statement stmt = connection.createStatement();
            if (connection.isValid(5)){
                Out.info(4,"Update request '" + query + "' success");
            }
            stmt.executeUpdate(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void sqlCreateDatabase(String DBname) {
        try {
            ResultSet resultSet = sendQuery("SHOW DATABASES LIKE '" + DBname + "'");

            if (resultSet.next()) {
                Out.info(3,"DataBase " + DBname + " exist");
            } else {
                sendUpdate("CREATE DATABASE `" + DBname + "`;");
                Out.alert(3,"Database " + DBname + " is not exist, so it was created");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void markov_chain_createchain(String TableName, String RowName){
        try{
            DatabaseMetaData md = connection.getMetaData();
            ResultSet resultSet = md.getTables(Main.PrimaryDatabase, null, TableName, null);

            if (resultSet.next()) {
                Out.info(3,"Table " + TableName + " exist");
            } else {
                sendUpdate("CREATE TABLE `" + Main.PrimaryDatabase + "`.`" + TableName + "` (`Word` varchar(80), `Matches` int(12));");
                Out.info(3,"Table " + TableName + " is not exist, so it was created");
            }

            resultSet = sendQuery("SELECT * FROM `" + Main.PrimaryDatabase + "`.`" + TableName + "` WHERE Word = '" + RowName + "'");
            if(resultSet.next()) {
                sendUpdate("UPDATE `" + Main.PrimaryDatabase + "`.`" + TableName + "` SET Matches = Matches + 1 WHERE Word = '" + RowName + "'");
                Out.info(3,"Record " + RowName + " exist, +1 match");
            } else {
                sendUpdate("INSERT INTO `" + Main.PrimaryDatabase + "`.`" + TableName + "`(`Word`, `Matches`) VALUES ('" + RowName + "', 1);");
                Out.info(3,"Record " + RowName + " is not exist, so it was created");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        Out.info(3,"Success, looking for next request");
        Out.info(3," ");
    }

    //чисто технически, этот метод ненужен, тупа интересно столько слов и предложений сьела нейронка за время её работы.
    static void markov_chain_sentenceaveragelength(Integer WordsCount, Integer SentenceCount) {
        try{
            DatabaseMetaData md = connection.getMetaData();
            ResultSet resultSet = md.getTables(Main.SecondaryDatabase, null, "sentenceaveragelength", null);

            if (resultSet.next()) {
                sendUpdate("UPDATE `" + Main.SecondaryDatabase + "`.`sentenceaveragelength` SET Words = Words + " + WordsCount + ";");
                sendUpdate("UPDATE `" + Main.SecondaryDatabase + "`.`sentenceaveragelength` SET Sentences = Sentences + " + SentenceCount + ";");
                Out.info(3,"Table 'sentenceaveragelength' exist");
            } else {
                sendUpdate("CREATE TABLE `" + Main.SecondaryDatabase + "`.`sentenceaveragelength` (`Words` int(255), `Sentences` int(255));");
                sendUpdate("INSERT INTO `" + Main.SecondaryDatabase + "`.`sentenceaveragelength` (`Words`, `Sentences`) VALUES ('0', '0');");
                Out.info(3,"Table 'sentenceaveragelength' is not exist, so it was created");
                markov_chain_sentenceaveragelength(WordsCount, SentenceCount);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    //Этот метод и следущий практически одно и то-же, но мне тупа не хватает опыта чтоб сделать из них один...
    //Точне мне просто впадлу делать тут третий метод, хочу решение лаконичнее.
    static void markov_chain_generateinfo(String TableName, String Item) {
        try{
            DatabaseMetaData md = connection.getMetaData();
            ResultSet resultSet = md.getTables(Main.SecondaryDatabase, null, TableName, null);

            if (resultSet.next()) {
                resultSet = sendQuery("SELECT * FROM `" + Main.SecondaryDatabase + "`.`" + TableName + "` WHERE " + TableName + " = '" + Item + "';");
                if(resultSet.next()) {
                    sendUpdate("UPDATE `" + Main.SecondaryDatabase + "`.`" + TableName + "` SET Matches = Matches + 1 WHERE " + TableName + " = '" + Item + "';");
                    Out.info(3,"Record `" + TableName + "`.`" + Item + "` exist, +1 match");
                } else {
                    sendUpdate("INSERT INTO `" + Main.SecondaryDatabase + "`.`" + TableName + "`(`" + TableName + "`, `Matches`) VALUES ('" + Item + "', 1);");
                    Out.info(3,"Record `" + TableName + "`.`" + Item + "` is not exist, so it was created");
                }
            } else {
                sendUpdate("CREATE TABLE `" + Main.SecondaryDatabase + "`.`" + TableName + "` (`" + TableName + "` varchar(80), `Matches` int(12));");
                Out.info(3,"Table `" + TableName + "` is not exist, so it was created");
                markov_chain_generateinfo(TableName, Item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void markov_chain_generateinfo(String TableName, Integer Item) {
        try{
            DatabaseMetaData md = connection.getMetaData();
            ResultSet resultSet = md.getTables(Main.SecondaryDatabase, null, TableName, null);

            if (resultSet.next()) {
                resultSet = sendQuery("SELECT * FROM `" + Main.SecondaryDatabase + "`.`" + TableName + "` WHERE " + TableName + " = '" + Item + "';");
                if(resultSet.next()) {
                    sendUpdate("UPDATE `" + Main.SecondaryDatabase + "`.`" + TableName + "` SET Matches = Matches + 1 WHERE " + TableName + " = '" + Item + "';");
                    Out.info(3,"Record `" + TableName + "`.`" + Item + "` exist, +1 match");
                } else {
                    sendUpdate("INSERT INTO `" + Main.SecondaryDatabase + "`.`" + TableName + "`(`" + TableName + "`, `Matches`) VALUES ('" + Item + "', 1);");
                    Out.info(3,"Record `" + TableName + "`.`" + Item + " is not exist, so it was created");
                }
            } else {
                sendUpdate("CREATE TABLE `" + Main.SecondaryDatabase + "`.`" + TableName + "` (`" + TableName + "` int(80), `Matches` int(12));");
                Out.info(3,"Table `" + TableName + "` is not exist, so it was created");
                markov_chain_generateinfo(TableName, Item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static String markov_chain_getdata(String Database, String TableName, Integer GenerateType, Integer RandomLimit){
        ResultSet resultSet;
        try{
            DatabaseMetaData md = connection.getMetaData();
            resultSet = md.getTables(Database, null, TableName, null);

            if (resultSet.next()) {
                String OrderBy;
                String Limit;
                switch (GenerateType){
                    case 1:
                        OrderBy = "RAND()";
                        Limit = "1";
                        break;
                    case 2:
                        OrderBy = "`matches` DESC";
                        Limit = "1";
                        break;
                    case 3:
                        OrderBy = "`matches` DESC";
                        Limit = String.valueOf(RandomLimit);
                        break;
                    default:
                        OrderBy = "asdf placeholder";
                        Limit = "asd";
                        break;
                }
                resultSet = sendQuery("SELECT * FROM `" + Database + "`.`" + TableName + "` ORDER BY " + OrderBy + " LIMIT " + Limit + ";");
                if (resultSet.next()){
                    Out.info(3,"Succsesfuly get data from " + TableName);
                    return GetRandomRow(resultSet).getString(1);
                } else {
                    Out.info(3,"Can't get data from " + TableName);
                    return null;
                }
            } else {
                Out.info(3,"Table `" + TableName + "` is not exist! Try to learn more.");
                return null;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        Out.info(3,"BROKEN(" + Database + "." + TableName + ")");
        return null;
    }

    static void resetDatabase(String Database){
        try {
            ResultSet resultSet = sendQuery("SHOW DATABASES LIKE 'markov_chain'");
            if (resultSet.next()) {
                sendUpdate("DROP DATABASE `" + Database + "`;");
                Out.info(3,"База " + Database + " стёрта");
            } else {
                Out.alert(3,"Базы " + Database + " и так не существует...");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static Integer GetResultSetSize(ResultSet resultSet){
        int size = 0;
        try {
            resultSet.last();
            size = resultSet.getRow();
            resultSet.first();
            Out.info(5,"ResultSet size is: " + size);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return size;
    }

    private static ResultSet GetRandomRow(ResultSet resultSet){
        int RandomRowNumber = rand.nextInt(  (GetResultSetSize(resultSet))+1);

        if (RandomRowNumber <= 0){
            RandomRowNumber = 1;
        }

        Out.info(5, "Random num: " + RandomRowNumber);

        try {
            resultSet.absolute(RandomRowNumber);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return resultSet;
    }
}
