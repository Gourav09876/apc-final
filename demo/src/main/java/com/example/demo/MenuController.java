
// package com.example.demo;

// import org.springframework.security.core.Authentication;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.stereotype.Controller;
// import org.springframework.ui.Model;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// import java.time.LocalDateTime;
// import java.util.Arrays;
// import java.util.List;
// import java.util.Map;
// import java.util.Optional;
// import java.util.stream.Collectors;

// @Controller
// public class MenuController {

//     private final MenuRepository menuRepository;
//     private final UserRepository userRepository;
//     private final PasswordEncoder passwordEncoder;
//     private final SuggestionRepository suggestionRepository;
//     private final UserVoteRepository userVoteRepository;
    
//     // Define the order of the days for consistent display
//     private final List<String> DAYS_OF_WEEK = Arrays.asList(
//             "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
//     );

//     public MenuController(MenuRepository menuRepository, UserRepository userRepository,
//                           PasswordEncoder passwordEncoder, SuggestionRepository suggestionRepository,
//                           UserVoteRepository userVoteRepository) {
//         this.menuRepository = menuRepository;
//         this.userRepository = userRepository;
//         this.passwordEncoder = passwordEncoder;
//         this.suggestionRepository = suggestionRepository;
//         this.userVoteRepository = userVoteRepository;
//     }

//     // --- Public Pages ---
//     @GetMapping("/")
//     public String homePage() { return "redirect:/login"; }
//     @GetMapping("/login")
//     public String loginPage() { return "login"; }
//     @GetMapping("/register")
//     public String showRegistrationForm() { return "register"; }
//     @PostMapping("/register/save")
//     public String saveUser(@RequestParam("username") String username, @RequestParam("password") String password, RedirectAttributes redirectAttributes) {
//         if (userRepository.findByUsername(username).isPresent()) {
//             redirectAttributes.addFlashAttribute("error", "Username already exists.");
//             return "redirect:/register";
//         }
//         User newUser = new User();
//         newUser.setUsername(username);
//         newUser.setPassword(passwordEncoder.encode(password));
//         newUser.setRole("ROLE_STUDENT");
//         userRepository.save(newUser);
//         redirectAttributes.addFlashAttribute("success", "Registration successful! Please log in.");
//         return "redirect:/login";
//     }

//     // --- Admin Dashboard ---
//     @GetMapping("/admin")
//     public String adminDashboard(Model model) {
//         // Fetch all menu items
//         List<Menu> allMenus = menuRepository.findAll();
        
//         // Debug: Print all menus to console
//         System.out.println("=== DEBUG: All Menus ===");
//         allMenus.forEach(menu -> System.out.println("ID: " + menu.getId() + 
//                                                      ", Name: " + menu.getName() + 
//                                                      ", Day: '" + menu.getDayOfWeek() + "'"));

//         // Build weekly menu map with all 7 days (with trim to handle spaces)
//         Map<String, List<Menu>> weeklyMenu = DAYS_OF_WEEK.stream()
//                 .collect(Collectors.toMap(
//                         day -> day,
//                         day -> allMenus.stream()
//                                        .filter(menu -> menu.getDayOfWeek() != null && 
//                                                       day.equalsIgnoreCase(menu.getDayOfWeek().trim()))
//                                        .collect(Collectors.toList())
//                 ));

//         // Debug: Print weekly menu structure
//         System.out.println("=== DEBUG: Weekly Menu Map ===");
//         weeklyMenu.forEach((day, menus) -> 
//             System.out.println(day + ": " + menus.size() + " items - " + 
//                              menus.stream().map(Menu::getName).collect(Collectors.joining(", ")))
//         );

//         // Suggestions
//         List<Suggestion> allSuggestions = suggestionRepository.findAll();

//         model.addAttribute("weeklyMenu", weeklyMenu);
//         model.addAttribute("daysOfWeek", DAYS_OF_WEEK);
//         model.addAttribute("suggestions", allSuggestions);
//         return "admin";
//     }

//     // --- Student Dashboard ---
//     @GetMapping("/student")
//     public String studentDashboard(Model model, Authentication authentication) {
//         User currentUser = userRepository.findByUsername(authentication.getName())
//                                          .orElseThrow();

//         // Fetch all menu items
//         List<Menu> allMenus = menuRepository.findAll();

//         // Build weekly menu map with all 7 days (with trim to handle spaces)
//         Map<String, List<Menu>> weeklyMenu = DAYS_OF_WEEK.stream()
//                 .collect(Collectors.toMap(
//                         day -> day,
//                         day -> allMenus.stream()
//                                        .filter(menu -> menu.getDayOfWeek() != null && 
//                                                       day.equalsIgnoreCase(menu.getDayOfWeek().trim()))
//                                        .collect(Collectors.toList())
//                 ));

//         // Suggestions submitted by current student
//         List<Suggestion> mySuggestions = suggestionRepository.findBySubmittedBy(currentUser.getUsername());

//         // User votes
//         Map<Long, String> userVotes = userVoteRepository.findByUser(currentUser)
//                 .stream()
//                 .collect(Collectors.toMap(vote -> vote.getMenu().getId(), UserVote::getVoteType));

//         model.addAttribute("weeklyMenu", weeklyMenu);
//         model.addAttribute("daysOfWeek", DAYS_OF_WEEK);
//         model.addAttribute("suggestions", mySuggestions);
//         model.addAttribute("userVotes", userVotes);
//         return "student";
//     }

//     // --- Add Menu Item ---
//     @PostMapping("/admin/add")
//     public String addMenuItem(@RequestParam("name") String name,
//                               @RequestParam("dayOfWeek") String dayOfWeek) {
//         Menu newMenu = new Menu();
//         newMenu.setName(name);
//         newMenu.setDayOfWeek(dayOfWeek.trim()); // Trim to remove any spaces
//         menuRepository.save(newMenu);
        
//         // Debug
//         System.out.println("Added menu item: " + name + " for day: '" + dayOfWeek + "'");
        
//         return "redirect:/admin";
//     }
    
//     // --- Vote Processing ---
//     @PostMapping("/student/vote/{menuId}/{voteType}")
//     public String processVote(@PathVariable Long menuId, @PathVariable String voteType, Authentication authentication) {
//         User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
//         Menu menu = menuRepository.findById(menuId).orElseThrow();
//         Optional<UserVote> existingVoteOpt = userVoteRepository.findByUserAndMenu(currentUser, menu);

//         if (existingVoteOpt.isPresent()) {
//             UserVote existingVote = existingVoteOpt.get();
//             if (existingVote.getVoteType().equals(voteType)) {
//                 userVoteRepository.delete(existingVote);
//                 if (voteType.equals("LIKE")) menu.setLikes(menu.getLikes() - 1);
//                 else menu.setDislikes(menu.getDislikes() - 1);
//             } else {
//                 if (existingVote.getVoteType().equals("LIKE")) menu.setLikes(menu.getLikes() - 1);
//                 else menu.setDislikes(menu.getDislikes() - 1);
//                 existingVote.setVoteType(voteType);
//                 userVoteRepository.save(existingVote);
//                 if (voteType.equals("LIKE")) menu.setLikes(menu.getLikes() + 1);
//                 else menu.setDislikes(menu.getDislikes() + 1);
//             }
//         } else {
//             UserVote newVote = new UserVote();
//             newVote.setUser(currentUser);
//             newVote.setMenu(menu);
//             newVote.setVoteType(voteType);
//             userVoteRepository.save(newVote);
//             if (voteType.equals("LIKE")) menu.setLikes(menu.getLikes() + 1);
//             else menu.setDislikes(menu.getDislikes() + 1);
//         }
//         menuRepository.save(menu);
//         return "redirect:/student";
//     }

//     // --- Add Suggestion ---
//     @PostMapping("/student/suggestion/add")
//     public String saveSuggestion(@RequestParam("content") String content, Authentication authentication) {
//         Suggestion newSuggestion = new Suggestion();
//         newSuggestion.setContent(content);
//         newSuggestion.setSubmittedBy(authentication.getName());
//         newSuggestion.setCreatedAt(LocalDateTime.now());
//         suggestionRepository.save(newSuggestion);
//         return "redirect:/student";
//     }

//     // --- Delete Menu Item ---
//     @PostMapping("/admin/delete/{id}")
//     public String deleteMenuItem(@PathVariable Long id) {
//         menuRepository.deleteById(id);
//         return "redirect:/admin";
//     }

//     // --- Delete Suggestion ---
//     @PostMapping("/admin/suggestion/delete/{id}")
//     public String deleteSuggestion(@PathVariable Long id) {
//         suggestionRepository.deleteById(id);
//         return "redirect:/admin";
//     }
// }

package com.example.demo;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class MenuController {

    private final MenuRepository menuRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SuggestionRepository suggestionRepository;
    private final UserVoteRepository userVoteRepository;
    
    // Define the order of the days for consistent display
    private final List<String> DAYS_OF_WEEK = Arrays.asList(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
    );

    public MenuController(MenuRepository menuRepository, UserRepository userRepository,
                          PasswordEncoder passwordEncoder, SuggestionRepository suggestionRepository,
                          UserVoteRepository userVoteRepository) {
        this.menuRepository = menuRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.suggestionRepository = suggestionRepository;
        this.userVoteRepository = userVoteRepository;
    }

    // --- Public Pages ---
    @GetMapping("/")
    public String homePage() { return "redirect:/login"; }
    @GetMapping("/login")
    public String loginPage() { return "login"; }
    @GetMapping("/register")
    public String showRegistrationForm() { return "register"; }
    @PostMapping("/register/save")
    public String saveUser(@RequestParam("username") String username, @RequestParam("password") String password, RedirectAttributes redirectAttributes) {
        if (userRepository.findByUsername(username).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "Username already exists.");
            return "redirect:/register";
        }
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole("ROLE_STUDENT");
        userRepository.save(newUser);
        redirectAttributes.addFlashAttribute("success", "Registration successful! Please log in.");
        return "redirect:/login";
    }

    // --- Admin Dashboard ---
    @GetMapping("/admin")
    public String adminDashboard(Model model) {
        Map<String, List<Menu>> weeklyMenu = menuRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(Menu::getDayOfWeek));
        
        List<Suggestion> allSuggestions = suggestionRepository.findAll();

        model.addAttribute("weeklyMenu", weeklyMenu);
        model.addAttribute("daysOfWeek", DAYS_OF_WEEK);
        model.addAttribute("suggestions", allSuggestions);
        return "admin";
    }

    // --- Student Dashboard ---
    @GetMapping("/student")
    public String studentDashboard(Model model, Authentication authentication) {
        User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
        Map<String, List<Menu>> weeklyMenu = menuRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(Menu::getDayOfWeek));
        List<Suggestion> mySuggestions = suggestionRepository.findBySubmittedBy(currentUser.getUsername());
        Map<Long, String> userVotes = userVoteRepository.findByUser(currentUser)
                .stream()
                .collect(Collectors.toMap(vote -> vote.getMenu().getId(), UserVote::getVoteType));
        model.addAttribute("weeklyMenu", weeklyMenu);
        model.addAttribute("daysOfWeek", DAYS_OF_WEEK);
        model.addAttribute("suggestions", mySuggestions);
        model.addAttribute("userVotes", userVotes);
        return "student";
    }

    // --- Add Menu Item ---
    @PostMapping("/admin/add")
    public String addMenuItem(@RequestParam("name") String name,
                              @RequestParam("dayOfWeek") String dayOfWeek) {
        
        // --- VALIDATION LOGIC ADDED HERE ---
        // The regex ".*\\d.*" checks if the string contains at least one digit.
        if (name.matches(".*\\d.*")) {
            // If a number is found, throw our custom exception.
            throw new InvalidFoodItemException("Not a valid food item: Name cannot contain numbers.");
        }
        
        Menu newMenu = new Menu();
        newMenu.setName(name);
        newMenu.setDayOfWeek(dayOfWeek.trim()); // Trim to remove any spaces
        menuRepository.save(newMenu);
        
        return "redirect:/admin";
    }
    
    // --- Vote Processing ---
    @PostMapping("/student/vote/{menuId}/{voteType}")
    public String processVote(@PathVariable Long menuId, @PathVariable String voteType, Authentication authentication) {
        User currentUser = userRepository.findByUsername(authentication.getName()).orElseThrow();
        Menu menu = menuRepository.findById(menuId).orElseThrow();
        Optional<UserVote> existingVoteOpt = userVoteRepository.findByUserAndMenu(currentUser, menu);

        if (existingVoteOpt.isPresent()) {
            UserVote existingVote = existingVoteOpt.get();
            if (existingVote.getVoteType().equals(voteType)) {
                userVoteRepository.delete(existingVote);
                if (voteType.equals("LIKE")) menu.setLikes(menu.getLikes() - 1);
                else menu.setDislikes(menu.getDislikes() - 1);
            } else {
                if (existingVote.getVoteType().equals("LIKE")) menu.setLikes(menu.getLikes() - 1);
                else menu.setDislikes(menu.getDislikes() - 1);
                existingVote.setVoteType(voteType);
                userVoteRepository.save(existingVote);
                if (voteType.equals("LIKE")) menu.setLikes(menu.getLikes() + 1);
                else menu.setDislikes(menu.getDislikes() + 1);
            }
        } else {
            UserVote newVote = new UserVote();
            newVote.setUser(currentUser);
            newVote.setMenu(menu);
            newVote.setVoteType(voteType);
            userVoteRepository.save(newVote);
            if (voteType.equals("LIKE")) menu.setLikes(menu.getLikes() + 1);
            else menu.setDislikes(menu.getDislikes() + 1);
        }
        menuRepository.save(menu);
        return "redirect:/student";
    }

    // --- Add Suggestion ---
    @PostMapping("/student/suggestion/add")
    public String saveSuggestion(@RequestParam("content") String content, Authentication authentication) {
        Suggestion newSuggestion = new Suggestion();
        newSuggestion.setContent(content);
        newSuggestion.setSubmittedBy(authentication.getName());
        newSuggestion.setCreatedAt(LocalDateTime.now());
        suggestionRepository.save(newSuggestion);
        return "redirect:/student";
    }

    // --- Delete Menu Item ---
    @PostMapping("/admin/delete/{id}")
    public String deleteMenuItem(@PathVariable Long id) {
        menuRepository.deleteById(id);
        return "redirect:/admin";
    }

    // --- Delete Suggestion ---
    @PostMapping("/admin/suggestion/delete/{id}")
    public String deleteSuggestion(@PathVariable Long id) {
        suggestionRepository.deleteById(id);
        return "redirect:/admin";
    }
}
