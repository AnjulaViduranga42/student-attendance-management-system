package lk.ijse.sams.dao;

import lk.ijse.sams.entity.Lecturer;
import lk.ijse.sams.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// DAO class for lecturer profiles and lecturer-subject assignments.
public class LecturerDAO {
    public int save(Lecturer lecturer) throws SQLException {
        String sql = "INSERT INTO lecturers (user_id, full_name, email, phone) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, lecturer.getUserId());
            statement.setString(2, lecturer.getFullName());
            statement.setString(3, lecturer.getEmail());
            statement.setString(4, lecturer.getPhone());
            statement.executeUpdate();
            ResultSet keys = statement.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Unable to create lecturer.");
    }

    public boolean update(Lecturer lecturer) throws SQLException {
        String sql = "UPDATE lecturers SET full_name = ?, email = ?, phone = ? WHERE lecturer_id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setString(1, lecturer.getFullName());
            statement.setString(2, lecturer.getEmail());
            statement.setString(3, lecturer.getPhone());
            statement.setInt(4, lecturer.getLecturerId());
            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int lecturerId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("DELETE FROM lecturers WHERE lecturer_id = ?")) {
            statement.setInt(1, lecturerId);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Lecturer> findAll() throws SQLException {
        List<Lecturer> lecturers = new ArrayList<>();
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM lecturers ORDER BY full_name");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                lecturers.add(map(resultSet));
            }
        }
        return lecturers;
    }

    public Lecturer findByUserId(int userId) throws SQLException {
        try (PreparedStatement statement = connection().prepareStatement("SELECT * FROM lecturers WHERE user_id = ?")) {
            statement.setInt(1, userId);
            ResultSet resultSet = statement.executeQuery();
            return resultSet.next() ? map(resultSet) : null;
        }
    }

    public void assignSubjects(int lecturerId, List<Integer> subjectIds) throws SQLException {
        Connection connection = connection();
        // Replace assignments atomically from the UI selection to avoid stale subject links.
        try (PreparedStatement delete = connection.prepareStatement("DELETE FROM lecturer_subjects WHERE lecturer_id = ?");
             PreparedStatement insert = connection.prepareStatement("INSERT INTO lecturer_subjects (lecturer_id, subject_id) VALUES (?, ?)")) {
            delete.setInt(1, lecturerId);
            delete.executeUpdate();
            for (Integer subjectId : subjectIds) {
                insert.setInt(1, lecturerId);
                insert.setInt(2, subjectId);
                insert.addBatch();
            }
            insert.executeBatch();
        }
    }

    public List<Integer> findSubjectIds(int lecturerId) throws SQLException {
        List<Integer> subjectIds = new ArrayList<>();
        try (PreparedStatement statement = connection().prepareStatement("SELECT subject_id FROM lecturer_subjects WHERE lecturer_id = ?")) {
            statement.setInt(1, lecturerId);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                subjectIds.add(resultSet.getInt("subject_id"));
            }
        }
        return subjectIds;
    }

    // Convert the current ResultSet row into a Lecturer entity.
    private Lecturer map(ResultSet resultSet) throws SQLException {
        return new Lecturer(
                resultSet.getInt("lecturer_id"),
                resultSet.getInt("user_id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("phone")
        );
    }

    private Connection connection() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }
}
