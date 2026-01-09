package com.bank.service;

import com.bank.dao.CompteDAO;
import com.bank.dao.OperationDAO;
import com.bank.model.Compte;
import com.bank.model.CompteCourant;
import com.bank.model.TypeOperation;

public class BanqueService {
    
    private CompteDAO compteDAO = new CompteDAO();
    private OperationDAO operationDAO = new OperationDAO();

    // السحب العادي (محمي بـ Synchronized)
    public void effectuerRetrait(Compte compte, double montant) throws Exception {
        synchronized (compte) {
            if (compte.getSolde() + getDecouvert(compte) >= montant) {
                compte.retirer(montant);
                compteDAO.updateSolde(compte);
                operationDAO.enregistrerOperation(compte, TypeOperation.RETRAIT, montant);
            } else {
                throw new Exception("Solde insuffisant !");
            }
        }
    }

    // التحويل الآمن (Anti-Deadlock Logic) - أهم جزء في المشروع تقنياً
    public void effectuerVirement(Compte de, Compte vers, double montant) throws Exception {
        
        // 1. ترتيب الأقفال لتجنب Deadlock
        // نقوم دائماً بحجز الحساب ذو الرقم الأصغر أولاً
        Compte lock1 = de.getId() < vers.getId() ? de : vers;
        Compte lock2 = de.getId() < vers.getId() ? vers : de;

        System.out.println("🔄 [Thread] Virement en cours (Securisé)...");

        synchronized (lock1) {
            // محاكاة تأخير بسيط لزيادة احتمال التصادم (للتجربة)
            try { Thread.sleep(10); } catch (InterruptedException e) {}

            synchronized (lock2) {
                // المنطقة الحرجة (Critical Section)
                if (de.getSolde() + getDecouvert(de) >= montant) {
                    de.retirer(montant);
                    vers.verser(montant);

                    // تحديث قاعدة البيانات
                    compteDAO.updateSolde(de);
                    compteDAO.updateSolde(vers);

                    // تسجيل العمليات
                    operationDAO.enregistrerOperation(de, TypeOperation.VIREMENT, montant);
                    operationDAO.enregistrerOperation(vers, TypeOperation.VERSEMENT, montant);
                    
                    System.out.println("✅ [Succès] Virement de " + montant + " DH effectué.");
                } else {
                    throw new Exception("Solde insuffisant pour le virement");
                }
            }
        }
    }

    private double getDecouvert(Compte c) {
        if (c instanceof CompteCourant) {
            return ((CompteCourant) c).getDecouvertAutorise();
        }
        return 0;
    }
}