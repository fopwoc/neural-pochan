package com.aspirin;

import java.sql.*;

class DatabaseWorker {

    private static boolean connectionState;
    private static Connection connection;
    DatabaseWorker(String URL, String user, String password) {
        connectionState = connectToDB(URL, user, password);
    }

    private boolean connectToDB(String URL, String user, String password){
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

    static void markov_chain_main(String firstword, String secondword) {
        markov_chain_createchain(firstword);
        markov_chain_match(firstword, secondword);

        Out.info(3,"Success, looking for next request");
        Out.info(3," ");
    }

    static void sqlCreateDatabase(String DBname) {
        try {
            ResultSet rs = sendQuery("SHOW DATABASES LIKE '" + DBname + "'");

            if (rs.next()) {
                Out.info(3,"DataBase " + DBname + " exist");
            } else {
                sendUpdate("CREATE DATABASE `" + DBname + "`;");
                Out.alert(3,"Database " + DBname + " is not exist, so it was created");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void markov_chain_createchain(String TableName){
        try{
            DatabaseMetaData md = connection.getMetaData();
            ResultSet rs = md.getTables("markov_chain", null, TableName, null);

            if (rs.next()) {
                Out.info(3,"Table " + TableName + " exist");
            } else {
                sendUpdate("CREATE TABLE `markov_chain`.`" + TableName + "` (`Word` varchar(80), `Matches` int(6));");
                Out.info(3,"Table " + TableName + " is not exist, so it was created");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void markov_chain_match(String TableName, String RowName) {
        try{
            ResultSet resultSet = sendQuery("SELECT * FROM `markov_chain`.`" + TableName + "` WHERE Word = '" + RowName + "'");
            if(resultSet.next()) {
                sendUpdate("UPDATE `markov_chain`.`" + TableName + "` SET Matches = Matches + 1 WHERE Word = '" + RowName + "'");
                Out.info(3,"Record " + RowName + " exist, +1 match");
            } else {
                sendUpdate("INSERT INTO `markov_chain`.`" + TableName + "`(`Word`, `Matches`) VALUES ('" + RowName + "', 1);");
                Out.info(3,"Record " + RowName + " is not exist, so it was created");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void markov_chain_sentenceaveragelength(Integer WordsCount, Integer SentenceCount) {
        try{
            DatabaseMetaData md = connection.getMetaData();
            ResultSet rs = md.getTables("markov_chain_generateinfo", null, "sentenceaveragelength", null);

            if (rs.next()) {
                sendUpdate("UPDATE `markov_chain_generateinfo`.`sentenceaveragelength` SET Words = Words + " + WordsCount + ";");
                sendUpdate("UPDATE `markov_chain_generateinfo`.`sentenceaveragelength` SET Sentences = Sentences + " + SentenceCount + ";");
                Out.info(3,"Table 'sentenceaveragelength' exist");
            } else {
                sendUpdate("CREATE TABLE `markov_chain_generateinfo`.`sentenceaveragelength` (`Words` int(255), `Sentences` int(255));");
                sendUpdate("INSERT INTO `markov_chain_generateinfo`.`sentenceaveragelength` (`Words`, `Sentences`) VALUES ('0', '0');");
                Out.info(3,"Table 'sentenceaveragelength' is not exist, so it was created");
                markov_chain_sentenceaveragelength(WordsCount, SentenceCount);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void markov_chain_generateinfo(String TableName, String Item) {
        try{
            DatabaseMetaData md = connection.getMetaData();
            ResultSet rs = md.getTables("markov_chain_generateinfo", null, TableName, null);

            if (rs.next()) {
                ResultSet resultSet = sendQuery("SELECT * FROM `markov_chain_generateinfo`.`" + TableName + "` WHERE " + TableName + " = '" + Item + "';");
                if(resultSet.next()) {
                    sendUpdate("UPDATE `markov_chain_generateinfo`.`" + TableName + "` SET Matches = Matches + 1 WHERE " + TableName + " = '" + Item + "';");
                    Out.info(3,"Record " + Item + " exist, +1 match");
                } else {
                    sendUpdate("INSERT INTO `markov_chain_generateinfo`.`" + TableName + "`(`" + TableName + "`, `Matches`) VALUES ('" + Item + "', 1);");
                    Out.info(3,"Record " + Item + " is not exist, so it was created");
                }
            } else {
                sendUpdate("CREATE TABLE `markov_chain_generateinfo`.`" + TableName + "` (`" + TableName + "` varchar(80), `Matches` int(6));");
                Out.info(3,"Table `" + TableName + "` is not exist, so it was created");
                markov_chain_generateinfo(TableName, Item);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    static void resetDatabase() {
        Out.alert(0,"СТИРАЮ ВСЮ БАЗУ ДАННЫХ");
        sendUpdate("DROP DATABASE `markov_chain`;");
        sendUpdate("DROP DATABASE `markov_chain_generateinfo`;");
        Out.alert(0,"ВСЁ СТЁРТО!!!!");
    }


}