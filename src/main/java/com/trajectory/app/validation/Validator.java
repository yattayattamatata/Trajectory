package com.trajectory.app.validation;


public class Validator{

// MIN and MAX Values
    private static final double MIN_MONETARY = 0.0;
    private static final double MAX_MONETARY = 1000000000000.0; // 1 Trillion
    private static final double MIN_RATE = 0.0;
    private static final double MAX_RATE = 100.0; // Rates greater than 100% are not accepted.
    private static final int MIN_PROJECTION_MONTHS = 12; // As outlined in SRS 1-100 years
    public static final int MAX_PROJECTION_MONTHS = 1200; // 100 years in months
    private static final int MIN_PROJECTION_YEARS = 1;
    public static final int MAX_PROJECTION_YEARS = 100;
    // private static final int MIN_NAME_LENGTH = 1; // Not used since isBlank method already enforces.
    private static final int MAX_NAME_LENGTH = 50;

// Helpers
    /**
     * Method that checks a user provided String to ensure it is not null or blank.
     * @param userString User provided string.
     * @return True if the String is null or blank.
     */
    private static boolean isBlank(String userString){
        return (userString == null || userString.isBlank());
    }

    /**
     * Method that will transform a user provided String into a Double.
     * @param userString User provided string.
     * @return Double if possible, null when failure.
     */
    private static Double getDouble(String userString){
        if(isBlank(userString)){return null;} // Ensure not blank.

        Double result;
        String trimmedString = userString.trim(); // Get rid of leading or trailing white spaces.
        int maxDecimal = 1,
            numDecimals = 0;

        for (int i = 0; i < trimmedString.length(); i++){ // Loop through to ensure numeric formatting.
            char current = trimmedString.charAt(i);
            if (current == '-'){ // Check to ensure a negative sign is only at the beginning.
               if (i != 0){
                return null;
               }
            }
            else if (current == '.'){ // Check to ensure at most one decimal sign.
                numDecimals ++;
                if (numDecimals > maxDecimal){
                    return null;
                }
            }
            else if (!(Character.isDigit(current))){ // Check to ensure all elements are numbers.
                return null;
            }
        }
        try {
            result = Double.parseDouble(trimmedString); // Ensure string is a Double.
        } catch (NumberFormatException e) {
            return null;
        }

        if (Double.isFinite(result)){return result;}
        else{return null;}
    }

    /**
     * Method that will transform a user provided String into an Integer.
     * @param userString User provided string.
     * @return Integer if possible, null when failure.
     */
    private static Integer getInt(String userString){
        if(isBlank(userString)){return null;} // Ensure not blank.

        Integer result;
        String trimmedString = userString.trim(); // Get rid of leading or trailing white spaces.

        for (int i = 0; i < trimmedString.length(); i++){ // Loop through to ensure numeric formatting.
            char current = trimmedString.charAt(i);
            if (current == '-'){ // Check to ensure a negative sign is only at the beginning.
               if (i != 0){
                return null;
               }
            }
            else if (!(Character.isDigit(current))){ // Check to ensure all elements are numbers.
                return null;
            }
        }

        try {
            result = Integer.parseInt(trimmedString); // Ensure string is an Integer.
        } catch (NumberFormatException e) {
            return null;
        }

        return result;
    }

    /**
     * Method that will check any double to ensure it is valid and return appropriate error messages.
     * @param label The type of value that is being checked.
     * @param userString User provided string.
     * @param min Minimum accepted value.
     * @param max Maximum accepted value.
     * @param orEqualToPermitted True when a value equal to the minimum is accepted, maximum is always inclusive.
     * @return Null when there are no errors, String describing error when error is found.
     */
    private static String checkDouble(String label, String userString, double min, double max, boolean orEqualToPermitted){
        String errorMessage;

        //Check for blank/empty field.
        if (isBlank(userString)){
            errorMessage = label + " cannot be empty.";
            return errorMessage;
        }

        // Check for invalid double.
        Double userDouble = getDouble(userString);
        if (userDouble == null){
            errorMessage = label + " must be a number.";
            return errorMessage;
        }

        // Check bounds
        if (orEqualToPermitted){
            if (userDouble < min){
                errorMessage = label + " must be at least " + String.format("%.2f",min) + ".";
                return errorMessage;
            }
        }
        else{
            if (userDouble <= min){
                errorMessage = label + " must be greater than " + String.format("%.2f",min) + ".";
                return errorMessage;
            }
        }
        if (userDouble > max){
            errorMessage = label + " is too large.";
            return errorMessage;
        }
        return null;
    }

    /**
     * Method that will check any integer to ensure it is valid and return appropriate error messages.
     * @param label The type of value that is being checked.
     * @param userString User provided string.
     * @param min Minimum accepted value.
     * @param max Maximum accepted value.
     * @return Null when there are no errors, String describing error when error is found.
     */
    private static String checkInteger(String label, String userString, int min, int max){
        String errorMessage;

        //Check for blank/empty field.
        if (isBlank(userString)){
            errorMessage = label + " cannot be empty.";
            return errorMessage;
        }

        // Check for invalid integer.
        Integer userInteger = getInt(userString);
        if (userInteger == null){
            errorMessage = label + " must be a whole number.";
            return errorMessage;
        }

        // Check bounds
        if (userInteger < min){
            errorMessage = label + " must be at least " + min + ".";
            return errorMessage;
        }

        if (userInteger > max){
            errorMessage = label + " must be at most " + max + ".";
            return errorMessage;
        }
        return null;
    }


// External
    /**
     * Method that will check a provided String to ensure it is not null, blank, or more than the max character count.
     * @param label  The type of value that is being checked.
     * @param userString User provided string.
     * @return Null when there are no errors, String describing error when error is found.
     */
    public static String validateName(String label, String userString){
        if (isBlank(userString)){return label + " cannot be empty.";}

        String trimmedString = userString.trim();
        if (trimmedString.length() > MAX_NAME_LENGTH){return label + " must be at most " + MAX_NAME_LENGTH + " characters.";}

        return null;
    }

    /**
     * Method that will check any monetary value to ensure it is valid and return appropriate error messages.
     * @param label The type of value that is being checked.
     * @param userString User provided string.
     * @return Null when there are no errors, String describing error when error is found.
     */
    public static String validateMoney(String label, String userString){
        return checkDouble(label, userString, MIN_MONETARY, MAX_MONETARY, true);

    }

    /**
     * Method that will check any payment value to ensure it is valid and return appropriate error messages.
     * @param label The type of value that is being checked.
     * @param userString User provided string.
     * @return Null when there are no errors, String describing error when error is found.
     */
    public static String validatePayment(String label, String userString){
        return checkDouble(label, userString, MIN_MONETARY, MAX_MONETARY, false);

    }

    /**
     * Method that will check any rate value to ensure it is valid and return appropriate error messages.
     * @param label The type of value that is being checked.
     * @param userString User provided string.
     * @return Null when there are no errors, String describing error when error is found.
     */
    public static String validateRate(String label, String userString){
        return checkDouble(label, userString, MIN_RATE, MAX_RATE, true);

    }

    /**
     * Method that will check any TimePeriod value to ensure it is valid and return appropriate error messages.
     * @param label The type of value that is being checked.
     * @param userString User provided string.
     * @param unit Years or Months based on user selected input on UI.
     * @return Null when there are no errors, String describing error when error is found.
     */
    public static String validateTimePeriod(String label, String userString, TimeCategory unit){
        if (unit == TimeCategory.MONTH){
            return checkInteger(label, userString, MIN_PROJECTION_MONTHS, MAX_PROJECTION_MONTHS);
        }
        else if (unit == TimeCategory.YEAR){
            return checkInteger(label, userString, MIN_PROJECTION_YEARS, MAX_PROJECTION_YEARS);
        }
        else{
            return "Select time unit.";
        }

    }
}
