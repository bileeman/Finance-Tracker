package com.finance.ui.listener;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.JLabel;

import com.finance.model.Transaction;
import com.finance.model.TransactionCategory;
import com.finance.model.TransactionType;
import com.finance.service.TransactionService;
import com.finance.theme.AppTheme;
import com.finance.ui.MainFrame;
import com.finance.ui.TransactionCard;

public class Filter {
    MainFrame mainFrame;
    private TransactionService transactionService;

    public Filter(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.transactionService = new TransactionService();
    }

    public void filterTransaction() {

        String username = mainFrame.getCurrentUsername();
        List<Transaction> transactions = transactionService.getTransactionsByUser(username);

        String filter = (String) mainFrame.getFilterCombo().getSelectedItem();

        if ("ALL".equals(filter)) {
            transactions = transactionService.getTransactionsByUser(username);

        } else if ("CATEGORY".equals(filter)) {
            TransactionCategory cat = (TransactionCategory) mainFrame.getCatCombo().getSelectedItem();
            if (TransactionCategory.ALL.equals(cat)) {
                transactions = transactionService.getTransactionsByUser(username);
            } else {
                transactions = transactionService.getTransactionsByCategory(username, cat);
            }

        } else if ("TYPE".equals(filter)) {
            TransactionType type = (TransactionType) mainFrame.getTypeCombo().getSelectedItem();
            if (TransactionType.ALL.equals(type)) {
                transactions = transactionService.getTransactionsByUser(username);
            } else {
                transactions = transactionService.getTransactionsByType(username, type);
            }

        } else if ("DATE".equals(filter)) {
            String period = (String) mainFrame.getPeriodCombo().getSelectedItem();

            if ("All".equals(period)) {
                transactions = transactionService.getTransactionsByUser(username);

            } else if ("Today".equals(period)) {
                Date today = stripTime(new Date());
                transactions = transactionService.getTransactionsByDateRange(username, today, today);

            } else if ("This Week".equals(period)) {
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                Date from = stripTime(cal.getTime());
                Date to = stripTime(new Date());
                transactions = transactionService.getTransactionsByDateRange(username, from, to);

            } else if ("This Month".equals(period)) {
                Calendar cal = Calendar.getInstance();
                cal.set(Calendar.DAY_OF_MONTH, 1);
                Date from = stripTime(cal.getTime());
                Date to = stripTime(new Date());
                transactions = transactionService.getTransactionsByDateRange(username, from, to);
            }
        }

        mainFrame.getCardPanel().removeAll();

        if (transactions.isEmpty()) {
            JLabel message = new JLabel("No Transaction Found");
            message.setFont(AppTheme.TITLE_FONT);
            message.setForeground(AppTheme.TEXT_SECONDARY);
            mainFrame.getCardPanel().add(message);
        } else {
            for (Transaction t : transactions) {

                OnUpdate onUpdate = new OnUpdate(mainFrame, t);
                OnDelete onDelete = new OnDelete(mainFrame, t);
                mainFrame.getCardPanel().add(new TransactionCard(t, onUpdate, onDelete));
            }
        }
        mainFrame.getCardPanel().revalidate();
        mainFrame.getCardPanel().repaint();
    }

    // Zeroes out hours/minutes/seconds so date comparisons against a SQL DATE column work correctly
    private Date stripTime(Date date) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}