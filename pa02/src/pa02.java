/*============================================================================
| Assignment: pa02 - Calculate the checksum of an input file given:
| -> the name of the input file,
| -> the checksum size of either 8, 16, or 32 bits
| Author: Joseph Torres
| Language: Java
| To Compile: javac pa02.java
| To Execute: java -> java pa02 inputFilename.txt checksumSize
| where inputFilename.txt is the input file
| and checksumSize is either 8, 16, or 32
| Note:
| All input files are simple 8 bit ASCII input
| All execute commands above have been tested on Eustis
| Class: CIS3360 - Security in Computing - Spring 2025
| Instructor: McAlpin
| Due Date: Mar 23, 2025
+===========================================================================*/

import java.util.HexFormat;
import java.nio.file.Files;
import java.nio.file.Path;

public class pa02 {
    public static void main(String[] args) throws Exception {
        // The two command line inputs: a txt file and a number dictating checksum size
        String inputFile = args[0];
        String checksumSizeString = args[1];

        // Where text found in txt file is stored.
        String inputText = "";

        // The input given from the txt file in bytes, as well as a hexadecimal formatter
        byte[] inputBytes;
        HexFormat hex = HexFormat.ofDelimiter(", ");

        // Info on the checksum, including its bit count, byte count, and whether the former is valid
        byte[] checksum;
        int checksumSize = 0;
        int byteCount;
        boolean checksumIsValid = true;

        // An array containing all valid checksum sizes.
        int[] validChecksumSizes = {8, 16, 32};

        // ---SECTION 1: File Scanning & Parsing---

        // Converts second command line input from a String to an int.
        try
        {
            checksumSize = Integer.parseInt(checksumSizeString);

            // Checks if checksum size input is a valid number.
            boolean sizeIsValid = false;

            for(int bitSize : validChecksumSizes)
            {
                if(checksumSize == bitSize)
                {
                    sizeIsValid = true;
                    break;
                }
            }

            // Invalidates the input if not a valid number.
            if(!sizeIsValid)
            {
                System.err.println("Valid checksum sizes are 8, 16, or 32");
                checksumIsValid = false;
            }
        }
        catch(Exception e)
        {
            // Invalidates the input if it is not an integer.
            System.err.println("Valid checksum sizes are 8, 16, or 32");
            checksumIsValid = false;
        }

        if(checksumIsValid)
        {
            // Reads input file, gets rid of all \r characters
            inputText = new String(Files.readAllBytes(Path.of(inputFile)));
            inputText = inputText.replace("\r", "");

            // Determines how many bytes the checksum consists of. Ignored if checksumSize isn't valid.
            byteCount = checksumSize / 8;

            // Pads the message if necessary
            for(int i = byteCount - (inputText.length() % byteCount); i > 0 && i < byteCount; --i)
            {
                inputText += "X";
            }

            // Converts the message string to bytes
            inputBytes = inputText.getBytes();

        // ---SECTION 2: Finding the Checksum---

            checksum = new byte[byteCount];

            // Outer Loop: keeps track of the current block of characters
            for(int block = 0; block < inputBytes.length; block += byteCount)
            {
                // Inner Loop: logic for adding to checksum character by character
                for(int checksumByte = 0; checksumByte < byteCount; ++checksumByte)
                {
                    // Stores the checksum byte's value before arithmetic
                    byte initialValue = checksum[checksumByte];

                    // Adds the input byte to the corresponding checksum byte
                    checksum[checksumByte] += inputBytes[block + checksumByte];

                    // Detects overflow and adds a bit accordingly
                    // Logic: If initial value was negative and the new checksum byte rose to 0+, overflow occurred
                    if((checksum[checksumByte] >= 0 && initialValue < 0) && checksumByte != 0)
                    {
                        ++checksum[checksumByte - 1];
                    }
                }
            }

        // ---SECTION 3: Output to Console---

            // Echoes the txt file
            PrintText(inputText);

            // Prints all checksum bytes in hex to a single string.
            String finalChecksum = "";
            for (byte b : checksum) {
                finalChecksum += hex.toHexDigits(b);
            }

            // Removes padded zeros
            finalChecksum = finalChecksum.replaceFirst("^0+", "");

            System.out.printf("%2d bit checksum is %8s for all %4d chars\n", checksumSize, finalChecksum, inputBytes.length);
        }
    }

    public static void PrintText(String input)
    {
        char[] text = input.toCharArray();
        for(int i = 0; i < text.length; ++i)
        {
            if((i % 80 == 0) && (i > 0))                                  // Prints newline after every 80 characters
            {
                System.out.println("");
            }

            System.out.print(text[i]);
        }

        System.out.println("");
    }
}

/*=============================================================================
| I Joseph Torres (jo667825) affirm that this program is
| entirely my own work and that I have neither developed my code together with
| any another person, nor copied any code from any other person, nor permitted
| my code to be copied or otherwise used by any other person, nor have I
| copied, modified, or otherwise used programs created by others. I acknowledge
| that any violation of the above terms will be treated as academic dishonesty.
+=============================================================================*/