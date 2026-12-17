package com.selassies.table.exception;

public class TableTakenException extends RuntimeException {

    public TableTakenException(Long tableId) {
        super("Table " + tableId + " is already taken for that date and time");
    }
}
