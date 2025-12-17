package com.example.Bill_generate.Service;

import com.example.Bill_generate.Model.Order;
import com.example.Bill_generate.Repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;

@Service
public class OrderService {

    @Autowired
    private WhatsAppService whatsAppService;

    @Autowired
    private OrderRepository orderRepo;

    private final String BILL_FOLDER = "bills/";
    private final String BILL_FILE = BILL_FOLDER + "orders.csv"; // 🔥 single file

    public String createOrderAndGenerateCSV(Order order) throws Exception {

        // Calculate GST (18%)
        double gst = order.getPrice() * 0.18;
        order.setgST(gst);

        // Calculate total amount
        double totalAmount = order.getPrice() + gst;
        order.setTotal_Amount(totalAmount);
        // save to DB
        Order savedOrder = orderRepo.save(order);

        // ensure folder exists
        File folder = new File(BILL_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        File file = new File(BILL_FILE);
        boolean fileExists = file.exists();

        // 🔥 append mode (true)
        FileWriter writer = new FileWriter(BILL_FILE, true);

        // write header only when file is new
        if (!fileExists) {
            writer.write("Order ID,Customer Name,Product Name,Quantity,Price,GST,Total Amount\n");
        }

        // append new row
        writer.write(
                savedOrder.getId() + "," +
                        savedOrder.getName() + "," +
                        savedOrder.getProd_name() + "," +
                        savedOrder.getQty() + "," +
                        savedOrder.getPrice() + "," +
                        savedOrder.getgST() + "," +
                        savedOrder.getTotal_Amount() + "\n"
        );

        writer.close();
        return BILL_FILE; // return path of single CSV file
    }

    public File getCSVFile() throws Exception {
        File file = new File(BILL_FILE);

        if (!file.exists()) {
            throw new Exception("Bill CSV file not found!");
        }

        return file;
    }
}
