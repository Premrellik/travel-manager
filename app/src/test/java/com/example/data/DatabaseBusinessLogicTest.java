package com.example.data;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import com.example.data.dao.CarDao;
import com.example.data.dao.DriverDao;
import com.example.data.dao.OwnerDao;
import com.example.data.database.AppDatabase;
import com.example.data.entity.Car;
import com.example.data.entity.Driver;
import com.example.data.entity.Owner;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
public class DatabaseBusinessLogicTest {

    private AppDatabase db;
    private DriverDao driverDao;
    private OwnerDao ownerDao;
    private CarDao carDao;

    @Before
    public void createDb() {
        Context context = ApplicationProvider.getApplicationContext();
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase.class)
                .allowMainThreadQueries()
                .build();
        driverDao = db.driverDao();
        ownerDao = db.ownerDao();
        carDao = db.carDao();
    }

    @After
    public void closeDb() {
        db.close();
    }

    @Test
    public void testSaveAndRetrieveValidDriver() {
        long now = System.currentTimeMillis();
        Driver driver = new Driver("Alex Miller", 32, 8, "New York, NY", "+1 555-0101", now, now);
        long id = driverDao.insert(driver);
        assertTrue(id > 0);

        Driver retrieved = driverDao.getDriverById(id);
        assertNotNull(retrieved);
        assertEquals("Alex Miller", retrieved.getName());
        assertEquals(32, retrieved.getAge());
        assertEquals(8, retrieved.getExperience());
        assertEquals("New York, NY", retrieved.getLocation());
        assertEquals("+1 555-0101", retrieved.getPhoneNumber());
    }

    @Test
    public void testDuplicateDriverPhoneCheck() {
        long now = System.currentTimeMillis();
        driverDao.insert(new Driver("Driver One", 25, 3, "Chicago", "+1 555-9999", now, now));

        Driver found = driverDao.findByPhone("+1 555-9999");
        assertNotNull(found);
        assertEquals("Driver One", found.getName());

        Driver notFound = driverDao.findByPhone("+1 555-0000");
        assertNull(notFound);
    }

    @Test
    public void testEditDriverDoesNotDuplicate() {
        long now = System.currentTimeMillis();
        Driver driver = new Driver("Original Name", 30, 5, "Miami", "+1 555-1111", now, now);
        long id = driverDao.insert(driver);

        driver.setDriverId(id);
        driver.setName("Updated Name");
        driver.setExperience(6);
        int rows = driverDao.update(driver);
        assertEquals(1, rows);

        Driver updated = driverDao.getDriverById(id);
        assertEquals("Updated Name", updated.getName());
        assertEquals(6, updated.getExperience());
    }

    @Test
    public void testDeleteDriverLeavesCarAndOwnerIntact() {
        long now = System.currentTimeMillis();
        long driverId = driverDao.insert(new Driver("Solo Driver", 40, 15, "Seattle", "+1 555-2222", now, now));
        long ownerId = ownerDao.insert(new Owner("Car Owner", "+1 555-3333", 45, "Seattle", now, now));
        long carId = carDao.insert(new Car("REG-101", "Sedan X", 2021, "Seattle", ownerId, now, now));

        // Delete driver
        driverDao.deleteById(driverId);
        assertNull(driverDao.getDriverById(driverId));

        // Verify car and owner still exist
        assertNotNull(ownerDao.getOwnerById(ownerId));
        assertNotNull(carDao.getCarById(carId));
    }

    @Test
    public void testSaveCarWithoutOwner() {
        long now = System.currentTimeMillis();
        Car car = new Car("REG-102", "Fleet Van", 2023, "Depot A", null, now, now);
        long carId = carDao.insert(car);
        assertTrue(carId > 0);

        Car retrieved = carDao.getCarById(carId);
        assertNotNull(retrieved);
        assertNull(retrieved.getOwnerId());
    }

    @Test
    public void testSaveCarWithNewOwnerTransactionally() {
        long now = System.currentTimeMillis();
        Car car = new Car("REG-103", "Executive SUV", 2024, "Airport Hub", null, now, now);
        Owner owner = new Owner("VIP Services Ltd", "+1 555-4444", null, "Airport Hub", now, now);

        long carId = db.insertCarWithNewOwner(car, owner);
        assertTrue(carId > 0);

        Car savedCar = carDao.getCarById(carId);
        assertNotNull(savedCar);
        assertNotNull(savedCar.getOwnerId());

        Owner savedOwner = ownerDao.getOwnerById(savedCar.getOwnerId());
        assertNotNull(savedOwner);
        assertEquals("VIP Services Ltd", savedOwner.getOwnerName());
    }

    @Test
    public void testAssociateCarWithExistingOwner() {
        long now = System.currentTimeMillis();
        long ownerId = ownerDao.insert(new Owner("Alice Wonder", "+1 555-7777", 35, "Boston", now, now));

        Car car = new Car("REG-104", "Electric Hatchback", 2023, "Boston", ownerId, now, now);
        long carId = carDao.insert(car);

        Car savedCar = carDao.getCarById(carId);
        assertNotNull(savedCar);
        assertEquals(Long.valueOf(ownerId), savedCar.getOwnerId());
    }

    @Test
    public void testDeleteCarKeepsOwnerRecord() {
        long now = System.currentTimeMillis();
        long ownerId = ownerDao.insert(new Owner("Bob Hope", "+1 555-8888", 50, "Denver", now, now));
        long carId = carDao.insert(new Car("REG-105", "Luxury Sedan", 2022, "Denver", ownerId, now, now));

        // Delete car
        carDao.deleteById(carId);
        assertNull(carDao.getCarById(carId));

        // Owner still exists even with 0 cars
        Owner owner = ownerDao.getOwnerById(ownerId);
        assertNotNull(owner);
        assertEquals("Bob Hope", owner.getOwnerName());
    }

    @Test
    public void testUnlinkCarsAndDeleteOwnerTransaction() {
        long now = System.currentTimeMillis();
        long ownerId = ownerDao.insert(new Owner("Multi Owner", "+1 555-5555", 42, "Austin", now, now));
        long car1Id = carDao.insert(new Car("REG-106", "Car One", 2020, "Austin", ownerId, now, now));
        long car2Id = carDao.insert(new Car("REG-107", "Car Two", 2021, "Austin", ownerId, now, now));

        // Verify owner has 2 cars
        List<Car> cars = ownerDao.getCarsForOwner(ownerId);
        assertEquals(2, cars.size());

        // Unlink and delete
        db.unlinkCarsAndDeleteOwner(ownerId);

        // Owner deleted
        assertNull(ownerDao.getOwnerById(ownerId));

        // Cars unlinked (ownerId == null), not deleted!
        Car car1 = carDao.getCarById(car1Id);
        Car car2 = carDao.getCarById(car2Id);
        assertNotNull(car1);
        assertNotNull(car2);
        assertNull(car1.getOwnerId());
        assertNull(car2.getOwnerId());
    }

    @Test
    public void testReassignCarsAndDeleteOwnerTransaction() {
        long now = System.currentTimeMillis();
        long oldOwnerId = ownerDao.insert(new Owner("Old Owner", "+1 555-6661", 40, "Phoenix", now, now));
        long newOwnerId = ownerDao.insert(new Owner("New Owner", "+1 555-6662", 38, "Phoenix", now, now));
        long carId = carDao.insert(new Car("REG-108", "Fleet Van", 2022, "Phoenix", oldOwnerId, now, now));

        // Reassign and delete
        db.reassignCarsAndDeleteOwner(oldOwnerId, newOwnerId);

        // Old owner deleted
        assertNull(ownerDao.getOwnerById(oldOwnerId));
        // New owner still exists
        assertNotNull(ownerDao.getOwnerById(newOwnerId));

        // Car reassigned to new owner
        Car car = carDao.getCarById(carId);
        assertNotNull(car);
        assertEquals(Long.valueOf(newOwnerId), car.getOwnerId());
    }

    @Test
    public void testSaveOwnerWithMultipleCarsTransaction() {
        long now = System.currentTimeMillis();
        Owner owner = new Owner("Sarah Connor", "+1 555-9000", 32, "Los Angeles", now, now);

        List<Car> cars = new java.util.ArrayList<>();
        cars.add(new Car("REG-201", "Jeep Wrangler", 2021, "LA West", null, now, now));
        cars.add(new Car("REG-202", "Ford Bronco", 2022, "LA West", null, now, now));
        cars.add(new Car("REG-203", "Toyota Tacoma", 2023, "LA North", null, now, now));

        long savedOwnerId = db.saveOwnerAndCars(owner, cars, null);
        assertTrue(savedOwnerId > 0);

        List<Car> savedCars = carDao.getCarsByOwnerIdSync(savedOwnerId);
        assertEquals(3, savedCars.size());
        for (Car savedCar : savedCars) {
            assertEquals(Long.valueOf(savedOwnerId), savedCar.getOwnerId());
        }
    }

    @Test
    public void testForceResetAllDataAndPrimaryKeySequence() {
        long now = System.currentTimeMillis();
        long driverId = driverDao.insert(new Driver("John Driver", 30, 5, "Miami", "+1 555-7777", now, now));
        long ownerId = ownerDao.insert(new Owner("Alice Owner", "+1 555-8888", 35, "Miami", now, now));
        long carId = carDao.insert(new Car("REG-109", "Sedan", 2023, "Miami", ownerId, now, now));

        assertTrue(driverId > 0);
        assertTrue(ownerId > 0);
        assertTrue(carId > 0);

        // Force reset all data
        db.forceResetAllData();

        // All tables should be empty
        assertNull(driverDao.getDriverById(driverId));
        assertNull(ownerDao.getOwnerById(ownerId));
        assertNull(carDao.getCarById(carId));

        // Insert new records - primary key auto-increment IDs should start back at 1
        long newDriverId = driverDao.insert(new Driver("New Driver", 25, 2, "Dallas", "+1 555-9999", now, now));
        long newOwnerId = ownerDao.insert(new Owner("New Owner", "+1 555-0000", 29, "Dallas", now, now));
        long newCarId = carDao.insert(new Car("REG-110", "New Car", 2024, "Dallas", newOwnerId, now, now));

        assertEquals(1L, newDriverId);
        assertEquals(1L, newOwnerId);
        assertEquals(1L, newCarId);
    }

    @Test
    public void testPhase22WeeklyTimelineGrouping() {
        long now = System.currentTimeMillis();
        long twoWeeksAgo = now - (14L * 24 * 60 * 60 * 1000);

        Driver currentDriver = new Driver("Current Driver", 30, 5, "Miami", "+1 555-1111", now, now);
        Driver oldDriver = new Driver("Old Driver", 40, 15, "Miami", "+1 555-2222", twoWeeksAgo, twoWeeksAgo);

        List<Driver> drivers = new java.util.ArrayList<>();
        drivers.add(currentDriver);
        drivers.add(oldDriver);

        List<com.example.util.WeeklySectionItem<Driver>> grouped = com.example.util.WeeklyGroupingUtils.groupAndFlatten(drivers, Driver::getCreatedAt);

        // Grouped list contains 2 headers + 2 record items = 4 total items
        assertEquals(4, grouped.size());
        assertEquals(com.example.util.WeeklySectionItem.TYPE_HEADER, grouped.get(0).getViewType());
        assertTrue(grouped.get(0).getHeaderTitle().startsWith("This Week"));
        assertEquals(1, grouped.get(0).getItemCount());

        // Test editing old driver updates updatedAt but preserves createdAt week
        oldDriver.setName("Updated Old Driver");
        oldDriver.setUpdatedAt(System.currentTimeMillis());

        List<com.example.util.WeeklySectionItem<Driver>> reGrouped = com.example.util.WeeklyGroupingUtils.groupAndFlatten(drivers, Driver::getCreatedAt);
        assertEquals(4, reGrouped.size());
        assertEquals(grouped.get(2).getWeekStartMs(), reGrouped.get(2).getWeekStartMs());
    }

    @Test
    public void testPhase23ExcelExporter() throws Exception {
        long now = System.currentTimeMillis();
        driverDao.insert(new Driver("Alice Exporter", 28, 4, "Seattle", "+1 555-0101", now, now));
        driverDao.insert(new Driver("Bob Exporter", 35, 10, "Portland", "+1 555-0102", now, now));

        List<Driver> allDrivers = driverDao.getAllDriversSync();
        assertEquals(2, allDrivers.size());

        List<Driver> searchDrivers = driverDao.searchDriversSync("Alice");
        assertEquals(1, searchDrivers.size());
        assertEquals("Alice Exporter", searchDrivers.get(0).getName());

        java.io.File tempFile = java.io.File.createTempFile("driver_export_test", ".xlsx");
        tempFile.deleteOnExit();

        final boolean[] success = new boolean[1];
        final int[] exportedRows = new int[1];

        com.example.util.DriverExcelExporter.exportDriversToUri(
                androidx.test.core.app.ApplicationProvider.getApplicationContext(),
                android.net.Uri.fromFile(tempFile),
                allDrivers,
                new com.example.data.repository.Callback<Integer>() {
                    @Override
                    public void onResult(Integer rowCount) {
                        success[0] = true;
                        exportedRows[0] = rowCount != null ? rowCount : 0;
                    }

                    @Override
                    public void onError(Throwable t) {
                        fail("Excel export failed: " + t.getMessage());
                    }
                }
        );

        Thread.sleep(300);
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertTrue(success[0]);
        assertEquals(2, exportedRows[0]);
        assertTrue(tempFile.length() > 0);
    }

    @Test
    public void testPhase21RecordCountQueries() {
        long now = System.currentTimeMillis();

        driverDao.insert(new Driver("Driver 1", 30, 5, "NY", "+1 555-001", now, now));
        driverDao.insert(new Driver("Driver 2", 32, 6, "NY", "+1 555-002", now, now));

        ownerDao.insert(new Owner("Owner 1", "+1 555-003", 40, "LA", now, now));

        carDao.insert(new Car("REG-301", "Car A", 2022, "LA", null, now, now));
        carDao.insert(new Car("REG-302", "Car B", 2023, "LA", null, now, now));
        carDao.insert(new Car("REG-303", "Car C", 2024, "LA", null, now, now));

        androidx.lifecycle.Observer<Integer> driverObserver = count -> assertEquals(2, count.intValue());
        androidx.lifecycle.Observer<Integer> ownerObserver = count -> assertEquals(1, count.intValue());
        androidx.lifecycle.Observer<Integer> carObserver = count -> assertEquals(3, count.intValue());

        LiveData<Integer> dCount = driverDao.getDriverCount();
        LiveData<Integer> oCount = ownerDao.getOwnerCount();
        LiveData<Integer> cCount = carDao.getCarCount();

        dCount.observeForever(driverObserver);
        oCount.observeForever(ownerObserver);
        cCount.observeForever(carObserver);

        dCount.removeObserver(driverObserver);
        oCount.removeObserver(ownerObserver);
        cCount.removeObserver(carObserver);
    }

    @Test
    public void testPhase25OwnerExcelExporter() throws Exception {
        long now = System.currentTimeMillis();
        long ownerId = ownerDao.insert(new Owner("Alice Owner", "+1 555-9001", 35, "Seattle", now, now));
        ownerDao.insert(new Owner("Bob Owner", "+1 555-9002", 42, "Portland", now, now));
        carDao.insert(new Car("REG-401", "Model S", 2023, "Seattle", ownerId, now, now));
        carDao.insert(new Car("REG-402", "Model X", 2024, "Seattle", ownerId, now, now));

        List<com.example.model.OwnerWithCarCount> allOwners = ownerDao.getAllOwnersWithCarCountSync();
        assertEquals(2, allOwners.size());

        List<com.example.model.OwnerWithCarCount> searchOwners = ownerDao.searchOwnersWithCarCountSync("Alice");
        assertEquals(1, searchOwners.size());
        assertEquals("Alice Owner", searchOwners.get(0).getOwner().getOwnerName());
        assertEquals(2, searchOwners.get(0).getCarCount());

        java.io.File tempFile = java.io.File.createTempFile("owner_export_test", ".xlsx");
        tempFile.deleteOnExit();

        final boolean[] success = new boolean[1];
        final int[] exportedRows = new int[1];

        com.example.util.OwnerExcelExporter.exportOwnersToUri(
                androidx.test.core.app.ApplicationProvider.getApplicationContext(),
                android.net.Uri.fromFile(tempFile),
                allOwners,
                new com.example.data.repository.Callback<Integer>() {
                    @Override
                    public void onResult(Integer rowCount) {
                        success[0] = true;
                        exportedRows[0] = rowCount != null ? rowCount : 0;
                    }

                    @Override
                    public void onError(Throwable t) {
                        fail("Owner Excel export failed: " + t.getMessage());
                    }
                }
        );

        Thread.sleep(300);
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertTrue(success[0]);
        assertEquals(2, exportedRows[0]);
        assertTrue(tempFile.length() > 0);
    }

    @Test
    public void testPhase24CarExcelExporter() throws Exception {
        long now = System.currentTimeMillis();
        long ownerId = ownerDao.insert(new Owner("Car Owner", "+1 555-5555", 40, "Chicago", now, now));
        carDao.insert(new Car("REG-501", "Sedan Car", 2022, "Chicago", ownerId, now, now));
        carDao.insert(new Car("REG-502", "Unassigned Car", 2023, "Chicago", null, now, now));

        List<com.example.model.CarWithOwner> allCars = carDao.getAllCarsWithOwnerSync();
        assertEquals(2, allCars.size());

        List<com.example.model.CarWithOwner> searchCars = carDao.searchCarsWithOwnerSync("Sedan");
        assertEquals(1, searchCars.size());
        assertEquals("Sedan Car", searchCars.get(0).getCar().getCarName());
        assertEquals("Car Owner", searchCars.get(0).getOwnerName());

        java.io.File tempFile = java.io.File.createTempFile("car_export_test", ".xlsx");
        tempFile.deleteOnExit();

        final boolean[] success = new boolean[1];
        final int[] exportedRows = new int[1];

        com.example.util.CarExcelExporter.exportCarsToUri(
                androidx.test.core.app.ApplicationProvider.getApplicationContext(),
                android.net.Uri.fromFile(tempFile),
                allCars,
                new com.example.data.repository.Callback<Integer>() {
                    @Override
                    public void onResult(Integer rowCount) {
                        success[0] = true;
                        exportedRows[0] = rowCount != null ? rowCount : 0;
                    }

                    @Override
                    public void onError(Throwable t) {
                        fail("Car Excel export failed: " + t.getMessage());
                    }
                }
        );

        Thread.sleep(300);
        org.robolectric.shadows.ShadowLooper.idleMainLooper();
        assertTrue(success[0]);
        assertEquals(2, exportedRows[0]);
        assertTrue(tempFile.length() > 0);
    }
}
