package com.inventoryManagement.inventory_managment.service;

import com.inventoryManagement.inventory_managment.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.boot.actuate.autoconfigure.tracing.TracingProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


//-------------in this if error came all will be rollback...if we dont want to rollback
//--------------then use 1. @Transactional propagation required new
//---------2.create @Transaction method saveBatch separate because doing flush didnt save record
//------------database says i got it but im waiting to be commited,
//------------and commit is done when transaction is completed


@Service

public class ProductBatchService {

    @PersistenceContext
    private EntityManager entityManager;


    //--------------------------------method 1-----------------------------------------
//---------in this if error occur whole batch will rollback---------
    @Transactional
    public void batchInsertSave(List<Product> products) {

        int batchSize = 100;

        for (int i = 0; i < products.size(); i++) {

            entityManager.persist(products.get(i));

            //  Flush + Clear every 100 records
            if (i > 0 && i % batchSize == 0) {

                entityManager.flush();  // send to DB
                entityManager.clear();  // clear memory
            }
        }

        //  final flush for remaining records
        entityManager.flush();
        entityManager.clear();
    }


    //-----------------------------------method 2-------------------------------------------
    //-------only and only batch with error will not save other batch will save
    //batch: 3---> 6th error  then only whole 3rd batch will rollback, next batches stll continue
    //-----that means rollback is done only for specific batch

//    public void saveProducts(List<Product> products) {
//
//        int batchSize = 100;
//
//        for (int i = 0; i < products.size(); i += batchSize) {
//
//            List<Product> batch = products.subList(
//                    i,
//                    Math.min(i + batchSize, products.size())
//            );
//
//            try {
//                saveBatch(batch);
//            } catch (Exception e) {
//                System.out.println(
//                        "Batch failed from index "
//                                + i + " to "
//                                + (i + batch.size() - 1)
//                );
//            }
//        }
//    }
//
//    @Transactional
//    public void saveBatch(List<Product> batch) {
//
//        for (Product product : batch) {
//            entityManager.persist(product);
//        }
//
//        entityManager.flush();
//        entityManager.clear();
//    }





    //---------------------------------method 3----------------------------------------------
    //-------this will create new transaction for every record
    //-------only and only data with error will not save other data will save
    //batch: 3---> 6th error  then before 6th and after 6th data will be save
    //-----that means rollback is done only for specific data
    //    public void saveProducts(List<Product> products) {
//
//        int batchSize = 100;
//
//        for (int i = 0; i < products.size(); i += batchSize) {
//
//            List<Product> batch = products.subList(
//                    i,
//                    Math.min(i + batchSize, products.size())
//            );
//
//            try {
//                saveBatch(batch);
//            } catch (Exception e) {
//                System.out.println(
//                        "Batch failed from index "
//                                + i + " to "
//                                + (i + batch.size() - 1)
//                );
//            }
//        }
//    }

//    @Transactional(
//            propagation = Propagation.REQUIRES_NEW
//    )
//    public void saveBatch(List<Product> batch) {
//
//        for (Product product : batch) {
//            entityManager.persist(product);
//        }
//
//        entityManager.flush();
//        entityManager.clear();
//    }

    //--------if want to do same thing without propagation then....
    //--------save one data at a time...which is not good....



}