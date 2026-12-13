package vn.iotstar;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import vn.iotstar.admin.AdminUserService;

@SpringBootTest
@Transactional
class AdminUserServiceTest {
    @Autowired AdminUserService admins;
    @Test void updateUsernameAndEmailRejectsDuplicates() {
        var created=admins.create("newmember","member@example.com","Thành viên mới","secret123","USER");
        var updated=admins.update(created.id(),"admin@iotstar.local","renamed","renamed@example.com","Thành viên mới","USER",true,"");
        assertEquals("renamed",updated.username());
        assertEquals("renamed@example.com",updated.email());
        assertThrows(IllegalArgumentException.class,()->admins.update(created.id(),"admin@iotstar.local","user","renamed@example.com","Thành viên mới","USER",true,""));
        assertThrows(IllegalArgumentException.class,()->admins.update(created.id(),"admin@iotstar.local","renamed","user@iotstar.local","Thành viên mới","USER",true,""));
    }
    @Test void canCreateSearchAndEditUsersButCannotRemoveOwnAdminRights() {
        var created=admins.create("newmember","member@example.com","Thành viên mới","secret123","USER");
        assertEquals(1,admins.list("member@example.com",0).getTotalElements());
        assertEquals(0,admins.productCount(created.id()));
        assertThrows(IllegalArgumentException.class,()->admins.update(created.id(),"member@example.com","newmember","member@example.com","Tên mới","USER",false,""));
        var updated=admins.update(created.id(),"admin@iotstar.local","newmember","member@example.com","Tên mới","USER",true,"");
        assertEquals("Tên mới",updated.fullName());
        admins.delete(created.id(),"admin@iotstar.local");
        assertEquals(0,admins.list("member@example.com",0).getTotalElements());
    }
}
