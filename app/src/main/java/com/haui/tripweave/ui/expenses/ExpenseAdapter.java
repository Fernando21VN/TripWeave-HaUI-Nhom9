package com.haui.tripweave.ui.expenses;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.haui.tripweave.R;
import com.haui.tripweave.model.Expense;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

final class ExpenseAdapter extends BaseAdapter {
    private final List<Expense> expenses;
    private final LayoutInflater inflater;
    ExpenseAdapter(Context context, List<Expense> expenses) {
        this.expenses=expenses;
        this.inflater=LayoutInflater.from(context);
    }
    @Override public int getCount(){return expenses.size();}
    @Override public Expense getItem(int i){return expenses.get(i);}
    @Override public long getItemId(int i){return expenses.get(i).id;}
    @Override public View getView(int position,View convertView,ViewGroup parent){
        View row=convertView==null?inflater.inflate(R.layout.row_expense,parent,false):convertView;
        Expense e=getItem(position);
        ((TextView)row.findViewById(R.id.tvRowTitle)).setText(e.title);
        ((TextView)row.findViewById(R.id.tvRowAmount)).setText(currency(e.amount));
        ((TextView)row.findViewById(R.id.tvRowMeta)).setText(e.category+"  ·  "+e.spentDate);
        TextView note=row.findViewById(R.id.tvRowNote);
        note.setText(e.note);note.setVisibility(e.note.isEmpty()?View.GONE:View.VISIBLE);
        return row;
    }
    static String currency(long amount) {
        return NumberFormat.getNumberInstance(new Locale("vi","VN")).format(amount)+" đ";
    }
}
