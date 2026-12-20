package ru.guu;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class TaskTest {
    @TempDir Path temp;
    TaskDatabase db() throws Exception { return new TaskDatabase(temp.resolve("tasks.db").toString()); }

    @Test void addAndDeleteById() throws Exception {
        TaskDatabase db = db();
        ViewModel m = new ViewModel(db);
        assertTrue(m.add("  Купить хлеб  "));
        assertEquals("Купить хлеб", m.tasks.get(0).name);
        assertFalse(m.tasks.get(0).done);
        int id = m.tasks.get(0).id;
        m.add("Купить хлеб");
        m.delete(m.tasks.get(0));
        assertEquals(1, db.read().size());
        assertNotEquals(id, db.read().get(0).id);
    }

    @Test void filtersAndImmediateUpdate() throws Exception {
        TaskDatabase db = db();
        ViewModel m = new ViewModel(db);
        m.add("Первая"); m.add("Вторая"); m.add("Третья");
        m.toggle(m.tasks.get(2));
        assertEquals(3, m.tasks.size());
        m.filter("Выполненные"); assertEquals(1, m.tasks.size());
        m.filter("Невыполненные"); assertEquals(2, m.tasks.size());
        int id = m.tasks.get(0).id;
        m.toggle(m.tasks.get(0));
        assertEquals(1, m.tasks.size());
        m.filter("Все");
        assertEquals(3, m.tasks.size());
        assertTrue(m.tasks.stream().filter(t -> t.id == id).findFirst().orElseThrow().done);
        assertEquals(3, db.read().size());
    }

    @Test void restartAndDoubleToggle() throws Exception {
        ViewModel m = new ViewModel(db());
        m.add("Проверка");
        m.toggle(m.tasks.get(0));
        ViewModel restarted = new ViewModel(db());
        assertTrue(restarted.tasks.get(0).done);
        restarted.toggle(restarted.tasks.get(0));
        assertFalse(new ViewModel(db()).tasks.get(0).done);
    }

    @Test void restartResetsOnlyFilter() throws Exception {
        ViewModel m = new ViewModel(db());
        m.add("Первая"); m.add("Вторая"); m.toggle(m.tasks.get(0));
        m.filter("Выполненные");
        ViewModel restarted = new ViewModel(db());
        assertEquals(2, restarted.tasks.size());
        assertTrue(restarted.tasks.get(0).done);
    }

    @Test void emptyInputAndNoSelection() throws Exception {
        ViewModel m = new ViewModel(db());
        assertFalse(m.add("  "));
        assertFalse(m.add(null));
        m.delete(null); m.toggle(null);
        assertTrue(m.tasks.isEmpty());
        assertEquals("Сначала выберите задачу", m.message.get());
    }
}
