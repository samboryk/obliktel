package com.phone.app;

import android.content.Context;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PhoneRepository {

    private final SubscriberDao subscriberDao;
    private final CityDao cityDao;
    private final CallDao callDao;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public PhoneRepository(Context context) {
        AppDatabase db = AppDatabase.getInstance(context);
        subscriberDao = db.subscriberDao();
        cityDao = db.cityDao();
        callDao = db.callDao();
    }

    public void insertSubscriber(Subscriber s, Runnable onDone) {
        executor.execute(() -> { subscriberDao.insert(s); if (onDone != null) onDone.run(); });
    }

    public void updateSubscriber(Subscriber s, Runnable onDone) {
        executor.execute(() -> { subscriberDao.update(s); if (onDone != null) onDone.run(); });
    }

    public void deleteSubscriber(Subscriber s, Runnable onDone) {
        executor.execute(() -> { subscriberDao.delete(s); if (onDone != null) onDone.run(); });
    }

    public LiveData<List<Subscriber>> getAllSubscribers() {
        return subscriberDao.getAll();
    }

    public void getSubscriberById(long id, Callback<Subscriber> cb) {
        executor.execute(() -> cb.onResult(subscriberDao.getById(id)));
    }

    public void getAllSubscribersSync(Callback<List<Subscriber>> cb) {
        executor.execute(() -> cb.onResult(subscriberDao.getAllSync()));
    }

    public void insertCity(City c, Runnable onDone) {
        executor.execute(() -> { cityDao.insert(c); if (onDone != null) onDone.run(); });
    }

    public void updateCity(City c, Runnable onDone) {
        executor.execute(() -> { cityDao.update(c); if (onDone != null) onDone.run(); });
    }

    public void deleteCity(City c, Runnable onDone) {
        executor.execute(() -> { cityDao.delete(c); if (onDone != null) onDone.run(); });
    }

    public LiveData<List<City>> getAllCities() {
        return cityDao.getAll();
    }

    public void getCityById(long id, Callback<City> cb) {
        executor.execute(() -> cb.onResult(cityDao.getById(id)));
    }

    public void getAllCitiesSync(Callback<List<City>> cb) {
        executor.execute(() -> cb.onResult(cityDao.getAllSync()));
    }

    public void insertCall(Call c, Runnable onDone) {
        executor.execute(() -> { callDao.insert(c); if (onDone != null) onDone.run(); });
    }

    public void updateCall(Call c, Runnable onDone) {
        executor.execute(() -> { callDao.update(c); if (onDone != null) onDone.run(); });
    }

    public void deleteCall(Call c, Runnable onDone) {
        executor.execute(() -> { callDao.delete(c); if (onDone != null) onDone.run(); });
    }

    public LiveData<List<CallWithDetails>> getAllCallsWithDetails() {
        return callDao.getAllWithDetails();
    }

    public void getCallById(long id, Callback<Call> cb) {
        executor.execute(() -> cb.onResult(callDao.getById(id)));
    }

    public void getCallWithDetailsById(long id, Callback<CallWithDetails> cb) {
        executor.execute(() -> cb.onResult(callDao.getByIdWithDetails(id)));
    }

    public interface Callback<T> {
        void onResult(T result);
    }
}
