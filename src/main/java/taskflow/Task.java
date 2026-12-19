package taskflow;

import java.time.LocalDate;

public class Task {
    private final int id;
    private final String titre;
    private Priorite priorite;
    private Status status;
    private LocalDate echeance;

//constructeurs pour une nouvelle tache

    public Task(int id, String titre, Priorite priorite, LocalDate echeance)
    {
        this(id, 
            titre, 
            priorite == null? Priorite.NORMALE: priorite, 
            echeance, 
            Status.A_FAIRE);
    }
//Constructeur lors du rechargement

    public Task(int id, String titre, Priorite priorite, LocalDate echeance, Status status)
    {
        if(id <= 0){
            throw new IllegalArgumentException("L'id doit etre positif");
        }
        if(titre == null || titre.isBlank()){
            throw new IllegalArgumentException("Le titre ne doit pas etre vide");
        }
        if(priorite == null || status == null){
            throw new IllegalArgumentException("La Priorite et le Statut sont obligatoires");
        }

        this.id = id;
        this.titre = titre;
        this.priorite = priorite;
        this.echeance = echeance;
        this.status = status;
    }
    //getters
    public int getId(){
        return id;
    }
    public String getTitre(){
        return titre;
    }
    public Priorite getPriorite(){
        return priorite;
    }
    public LocalDate getEcheance(){
        return echeance;
    }
    public Status getStatus(){
        return status;
    }

    //modifier la priorite
    public void setPriorite(Priorite priorite){
        if(priorite == null){
            throw new IllegalArgumentException("La priorite est obligatoire");
        }
        this.priorite = priorite;
    }

    //marquer la tache comme "done"
    public void terminer(){
        if(status == Status.TERMINEE){
            throw new IllegalArgumentException("Cette tache est deja terminee");
        }
        this.status = Status.TERMINEE;
    }

    //modifier echeance
    public void setEcheance(LocalDate echeance){
        this.echeance = echeance;
    }

    public boolean estEnRetard(LocalDate dateReference) {

    if (dateReference == null) {
        throw new IllegalArgumentException(
            "La date de référence est obligatoire."
        );
    }

    return status != Status.TERMINEE
        && echeance != null
        && echeance.isBefore(dateReference);
}
}


