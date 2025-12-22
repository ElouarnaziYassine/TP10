package ma.projet.restclient.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import ma.projet.R;
import ma.projet.restclient.entities.Compte;

public class CompteAdapter extends RecyclerView.Adapter<CompteAdapter.CompteViewHolder> {

    public interface OnItemClickListener {
        void onUpdateClick(Compte compte);
        void onDeleteClick(Compte compte);
    }

    private final List<Compte> comptes = new ArrayList<>();
    private final OnItemClickListener listener;

    public CompteAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CompteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_compte, parent, false);
        return new CompteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompteViewHolder holder, int position) {
        Compte account = comptes.get(position);
        holder.bind(account, listener);
    }

    @Override
    public int getItemCount() {
        return comptes.size();
    }

    public void setDataList(List<Compte> newData) {
        this.comptes.clear();
        if (newData != null) {
            this.comptes.addAll(newData);
        }
        notifyDataSetChanged();
    }

    static class CompteViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvId, tvSolde, tvType, tvDate;
        private final View btnDelete, btnUpdate;

        public CompteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvId);
            tvSolde = itemView.findViewById(R.id.tvSolde);
            tvType = itemView.findViewById(R.id.tvType);
            tvDate = itemView.findViewById(R.id.tvDate);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnUpdate = itemView.findViewById(R.id.btnEdit);
        }

        public void bind(final Compte item, final OnItemClickListener actionListener) {
            tvId.setText("Compte #" + item.getId());
            tvSolde.setText(String.format(Locale.getDefault(), "Solde: %.2f DH", item.getSolde()));
            tvType.setText("Type: " + item.getType());
            tvDate.setText("Créé le: " + item.getDateCreation());

            btnUpdate.setOnClickListener(v -> actionListener.onUpdateClick(item));
            btnDelete.setOnClickListener(v -> actionListener.onDeleteClick(item));
        }
    }
}
