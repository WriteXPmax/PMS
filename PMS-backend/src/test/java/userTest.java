
import java.util.Date;

import com.pms.Main;
import com.pms.pojo.User;
import com.pms.service.DataAnalysisService;
import com.pms.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;

@SpringBootTest(classes = Main.class)
public class userTest {
    @Resource
    private UserService userService;
    @Resource
    private DataAnalysisService dataAnalysisService;

    @Test
    public void userTest(){
        User user = new User();
        user.setUsername("doubao1");
        user.setUserAccount("123");
        user.setAvatarUrl("");
        user.setGender(0);
        user.setUserPassword("123");
        user.setPhone("123");
        user.setEmail("123");
        user.setUserStatus(0);
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        user.setIsDelete(0);
        user.setTags("");

        userService.save(user);

    }

    @Test
    void userRegister(){
        long result = userService.userRegister("jack102","123456789","123456789");
        System.out.println(result);
    }


}
