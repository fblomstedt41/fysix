package net.force2dev.fysix2.clientcore.internal;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.force2dev.fysix2.clientcore.api.EditorSession;
import net.force2dev.fysix2.clientcore.api.EditorSession.Kind;
import net.force2dev.fysix2.editorcore.api.CampaignCheck;
import net.force2dev.fysix2.editorcore.api.CampaignDocument;
import net.force2dev.fysix2.editorcore.api.Problem;
import net.force2dev.fysix2.format.api.CampaignDef;
import net.force2dev.fysix2.format.api.FormatException;
import net.force2dev.fysix2.format.api.Formats;

/**
 * The campaign tool (FX_R11.19, docs/adr/0074): the campaign's page in the property panel, where a
 * campaign is made or opened, named and described, given missions from those there are, each moved
 * up and down, opened by others of the campaign, or removed, and saved among the player's own
 * files. The campaign is a document of its own beside the level ({@link CampaignDocument}); every
 * change is a step of it, undone and done again while the tool is in hand. Which missions there are
 * is asked of the game's files and the player's; what is wrong with the campaign is the check's to
 * list ({@link CampaignCheck}).
 */
final class CampaignTool {

  /** The folder of the player's own campaigns among the player's files. */
  private static final String OWN_CAMPAIGNS = "campaigns";

  /** The button that starts a new campaign. */
  private static final String NEW = "campaignPage.new";

  /** The button that saves the campaign. */
  private static final String SAVE = "campaignPage.save";

  /** The row that adds a mission. */
  private static final String ADD = "campaignPage.add";

  /** The row that shows the campaign's file. */
  private static final String FILE = "campaignPage.file";

  /** The rows of the campaign's texts, by the format's names. */
  private static final String NAME = "name";

  private static final String DESCRIPTION = "description";

  /** A mission's rows, by its place: itself, what opens it, and its buttons. */
  private static final String MISSIONS = "missions.";

  private static final String AFTER = "after";
  private static final String UP = "up";
  private static final String DOWN = "down";
  private static final String REMOVE = "remove";

  private static final Pattern ENTRY =
      Pattern.compile("missions\\.(\\d+)\\.(" + AFTER + "|" + UP + "|" + DOWN + "|" + REMOVE + ")");

  /**
   * A mission file a campaign can name.
   *
   * @param name the mission's name, as its file gives it
   * @param broken why the file cannot be read; empty when it can
   */
  private record MissionFile(String name, String broken) {}

  private final EditorModel m;

  /** The campaign in hand; null until one is made or opened. */
  private CampaignDocument document;

  /** Whether the campaign's file is one of the player's own, which saving writes again. */
  private boolean own;

  /** The mission files there are, by path, as last looked for. */
  private Map<String, MissionFile> missions = new LinkedHashMap<>();

  private CampaignDef checkedCampaign;
  private List<Problem> checked = List.of();

  CampaignTool(EditorModel model) {
    this.m = model;
  }

  // ---- The files

  /**
   * Looks for the mission files there are: the game's, then the player's own, each with its
   * mission's name. An own file under a path the game has is the game's here: a campaign names a
   * mission by its path, and the path does not say which (docs/adr/0074).
   */
  void lookForMissions() {
    Map<String, MissionFile> found = new LinkedHashMap<>();
    for (int i = 0; i < m.data.missionPaths.size(); i++) {
      found.put(m.data.missionPaths.get(i), new MissionFile(m.data.missions.get(i).name(), ""));
    }
    for (String path : m.ownMissions()) {
      if (!found.containsKey(path)) {
        found.put(path, ownMission(path));
      }
    }
    missions = found;
    // The check is made again with the files there are now.
    checkedCampaign = null;
  }

  private MissionFile ownMission(String path) {
    try {
      byte[] bytes = m.home.read(path);
      byte[] file = bytes == null ? new byte[0] : bytes;
      return new MissionFile(Formats.readMission(new ByteArrayInputStream(file), path).name(), "");
    } catch (RuntimeException e) {
      // The file is there, so a campaign may name it; why it cannot be read is said beside it.
      return new MissionFile("", failed(e));
    }
  }

  /** Passes an error on to the player as words, for a line that says more around it. */
  private static String failed(RuntimeException e) {
    return e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage();
  }

  /** The player's own campaigns, as paths among the player's files. */
  private List<String> ownCampaigns() {
    List<String> paths = new ArrayList<>();
    for (String name : m.home.list(OWN_CAMPAIGNS)) {
      if (name.endsWith(".json")) {
        paths.add(OWN_CAMPAIGNS + "/" + name);
      }
    }
    return paths;
  }

  /**
   * The campaigns that can be opened, as the list of files names them: the game's, then the
   * player's own.
   *
   * @return their lines
   */
  List<String> files() {
    List<String> lines = new ArrayList<>();
    for (String path : GameData.CAMPAIGNS) {
      lines.add(m.texts.format("editor.campaignShipped", path));
    }
    for (String path : ownCampaigns()) {
      lines.add(m.texts.format("editor.campaignOwn", path));
    }
    return lines;
  }

  /**
   * Opens a campaign of {@link #files()} and takes the tool in hand. One that cannot be opened, for
   * whatever reason, is named with the reason, and the campaign in hand stays, as for a level.
   *
   * @param index its place in {@link #files()}
   */
  void open(int index) {
    boolean isOwn = index >= GameData.CAMPAIGNS.size();
    String path =
        isOwn
            ? ownCampaigns().get(index - GameData.CAMPAIGNS.size())
            : GameData.CAMPAIGNS.get(index);
    try {
      byte[] bytes = isOwn ? m.home.read(path) : m.data.read.apply(path);
      document = CampaignDocument.open(bytes == null ? new byte[0] : bytes, path);
      own = isOwn;
      m.tool(EditorSession.Tool.CAMPAIGN);
      m.status = m.texts.format("editor.opened", path);
    } catch (FormatException e) {
      m.status = m.failed("editor.campaignCannotOpen", e);
    } catch (RuntimeException e) {
      m.logger.log(
          System.Logger.Level.WARNING, "a campaign could not be opened in the editor: " + path, e);
      m.status = m.texts.format("editor.campaignCannotOpen", path + ": " + failed(e));
    }
  }

  /** Starts a new campaign, named in the interface's language, with no mission. */
  private void create() {
    document = CampaignDocument.create(m.texts.get("editor.campaignNew"));
    own = false;
    m.campaignChanged();
  }

  /**
   * Saves the campaign among the player's own files, through the format: one of the player's own in
   * its file, a new one or one of the game's under the file its name makes, unless another campaign
   * has that file. A campaign the format refuses is not written, and the status says why.
   */
  private void save() {
    String path = document.fileName();
    if (!own) {
      String file = EditorModel.ownFile(document.campaign().name());
      if (file == null) {
        m.status = m.texts.get("editor.campaignBadName");
        return;
      }
      path = OWN_CAMPAIGNS + "/" + file + ".json";
      if (ownCampaigns().contains(path)) {
        m.status = m.texts.format("editor.campaignFileTaken", path);
        return;
      }
    }
    try {
      byte[] bytes = document.file(path);
      if (!m.home.write(path, bytes)) {
        m.status = m.texts.format("editor.campaignCannotWrite", path);
        return;
      }
      document.saved(path);
      own = true;
      m.campaignChanged();
      m.status =
          m.texts.format(
              problems().isEmpty() ? "editor.campaignSaved" : "editor.campaignSavedProblems", path);
    } catch (FormatException e) {
      m.status = m.failed("editor.campaignCannotSave", e);
    }
  }

  /**
   * Whether the campaign has changes that are not saved.
   *
   * @return true when letting it go would lose something
   */
  boolean modified() {
    return document != null && document.modified();
  }

  // ---- Undo and the check

  boolean canUndo() {
    return document != null && document.canUndo();
  }

  boolean canRedo() {
    return document != null && document.canRedo();
  }

  /** Undoes the campaign's latest change; with none, the status says so. */
  void undo() {
    if (canUndo()) {
      document.undo();
      m.campaignChanged();
    } else {
      m.status = m.texts.get("editor.nothingToUndo");
    }
  }

  /** Does the campaign's latest undone change again; with none, the status says so. */
  void redo() {
    if (canRedo()) {
      document.redo();
      m.campaignChanged();
    } else {
      m.status = m.texts.get("editor.nothingToRedo");
    }
  }

  /**
   * What the check finds wrong with the campaign in hand, with the mission files there are.
   *
   * @return the problems; none without a campaign
   */
  List<Problem> problems() {
    if (document == null) {
      return List.of();
    }
    CampaignDef campaign = document.campaign();
    if (!campaign.equals(checkedCampaign)) {
      checked = CampaignCheck.check(campaign, List.copyOf(missions.keySet()));
      checkedCampaign = campaign;
    }
    return checked;
  }

  // ---- The page

  /** Tells whether a campaign is in hand: one made or opened. */
  boolean inHand() {
    return document != null;
  }

  /**
   * The window's title while the campaign is what is being built: its name, its file or that it has
   * none yet, and whether it has changes not saved.
   */
  String windowTitle() {
    String file =
        document.fileName() == null ? m.texts.get("editor.campaignNotSaved") : document.fileName();
    return m.texts.format(
        document.modified() ? "editor.titleCampaignModified" : "editor.titleCampaign",
        document.campaign().name(),
        file);
  }

  /**
   * The heading of the campaign's page.
   *
   * @return the campaign's name, or that none is open
   */
  String title() {
    return m.texts.format(
        "editor.campaignTitle",
        document == null ? m.texts.get("editor.campaignNone") : document.campaign().name());
  }

  /**
   * The rows of the campaign's page.
   *
   * @return the rows
   */
  List<PropertyRows.Row> rows() {
    Texts texts = m.texts;
    List<PropertyRows.Row> rows = new ArrayList<>();
    if (document == null) {
      rows.add(
          info(FILE, texts.get("editor.campaignNone"), texts.get("editor.campaignNoneHelp"), ""));
      rows.add(MissionRows.button(NEW, texts, "editor.campaignNew", "editor.campaignNewHelp", ""));
      return rows;
    }
    CampaignDef campaign = document.campaign();
    String file =
        document.fileName() == null ? texts.get("editor.campaignNotSaved") : document.fileName();
    rows.add(
        info(
            FILE,
            texts.get("editor.campaignFile"),
            texts.get("editor.campaignFileHelp"),
            document.modified() ? texts.format("editor.campaignModified", file) : file));
    rows.add(typed(NAME, "editor.campaignName", "editor.campaignNameHelp", campaign.name()));
    rows.add(
        typed(
            DESCRIPTION,
            "editor.campaignDescription",
            "editor.campaignDescriptionHelp",
            campaign.description()));
    List<String> order = new ArrayList<>();
    campaign.missions().forEach(entry -> order.add(entry.mission()));
    for (int i = 0; i < order.size(); i++) {
      missionRows(campaign.missions().get(i), i, order, rows);
    }
    // A mission is added from those there are and not yet in the campaign.
    List<String> words = new ArrayList<>(List.of(texts.get("editor.campaignAddNone")));
    List<Boolean> chosen = new ArrayList<>(List.of(true));
    List<Object> values = new ArrayList<>(List.of(""));
    for (String path : missions.keySet()) {
      if (!order.contains(path)) {
        words.add(word(path));
        chosen.add(false);
        values.add(path);
      }
    }
    rows.add(
        MissionRows.row(
            ADD,
            texts.get("editor.campaignAdd"),
            texts.get("editor.campaignAddHelp"),
            Kind.CHOICE,
            words.get(0),
            texts.format("editor.preset", words.get(0)),
            words,
            chosen,
            values));
    rows.add(MissionRows.button(SAVE, texts, "editor.campaignSave", "editor.campaignSaveHelp", ""));
    rows.add(MissionRows.button(NEW, texts, "editor.campaignNew", "editor.campaignNewHelp", ""));
    return rows;
  }

  /**
   * The rows of one mission: its file and name, the other missions that open it, each turned on or
   * off, and its buttons. A name it holds that is no other mission of the campaign is offered too,
   * so that it shows and can be turned off.
   */
  private void missionRows(
      CampaignDef.Entry entry, int at, List<String> order, List<PropertyRows.Row> rows) {
    Texts texts = m.texts;
    String heading = texts.format("editor.campaignHeading", at + 1);
    String path = MISSIONS + at;
    rows.add(
        info(
            path,
            texts.format("editor.campaignEntry", at + 1),
            texts.get("editor.campaignEntryHelp"),
            word(entry.mission())));
    List<String> words = new ArrayList<>();
    List<Boolean> chosen = new ArrayList<>();
    List<Object> values = new ArrayList<>();
    List<String> opening = new ArrayList<>();
    for (int o = 0; o < order.size(); o++) {
      if (o != at) {
        words.add(texts.format("editor.campaignOther", o + 1, shortName(order.get(o))));
        chosen.add(entry.after().contains(order.get(o)));
        values.add(order.get(o));
      }
    }
    for (String name : entry.after()) {
      if (!values.contains(name)) {
        words.add(texts.format("editor.campaignOutside", name));
        chosen.add(true);
        values.add(name);
      }
    }
    for (int w = 0; w < words.size(); w++) {
      if (chosen.get(w)) {
        opening.add(words.get(w));
      }
    }
    if (!values.isEmpty()) {
      rows.add(
          MissionRows.row(
              path + "." + AFTER,
              heading + texts.get("editor.campaignAfter"),
              texts.get("editor.campaignAfterHelp"),
              Kind.CHOICES,
              opening.isEmpty() ? texts.get("editor.none") : String.join(", ", opening),
              MissionRows.none(texts),
              words,
              chosen,
              values));
    }
    if (at > 0) {
      rows.add(
          MissionRows.button(
              path + "." + UP, texts, "editor.campaignUp", "editor.campaignUpHelp", heading));
    }
    if (at < order.size() - 1) {
      rows.add(
          MissionRows.button(
              path + "." + DOWN, texts, "editor.campaignDown", "editor.campaignDownHelp", heading));
    }
    rows.add(
        MissionRows.button(
            path + "." + REMOVE,
            texts,
            "editor.campaignRemove",
            "editor.campaignRemoveHelp",
            heading));
  }

  /** A mission as the page names it: its file, and its name or why there is none. */
  private String word(String path) {
    MissionFile file = missions.get(path);
    if (file == null) {
      return m.texts.format("editor.campaignMissionMissing", path);
    }
    return file.broken().isEmpty()
        ? m.texts.format("editor.campaignMissionWord", path, file.name())
        : m.texts.format("editor.campaignMissionBroken", path, file.broken());
  }

  /** A mission's name, or its file when the name cannot be read. */
  private String shortName(String path) {
    MissionFile file = missions.get(path);
    return file == null || !file.broken().isEmpty() ? path : file.name();
  }

  private PropertyRows.Row info(String path, String label, String help, String value) {
    return MissionRows.row(
        path,
        label,
        help,
        Kind.INFO,
        value,
        MissionRows.none(m.texts),
        List.of(),
        List.of(),
        List.of());
  }

  private PropertyRows.Row typed(String path, String label, String help, String value) {
    return MissionRows.row(
        path,
        m.texts.get(label),
        m.texts.get(help),
        Kind.TEXT,
        value,
        MissionRows.none(m.texts),
        List.of(),
        List.of(),
        List.of());
  }

  // ---- What the rows do

  /**
   * A text typed in a row of the page: the campaign's name or its description.
   *
   * @param row the row
   * @param text what was typed
   */
  void enter(PropertyRows.Row row, String text) {
    String path = row.shown().path();
    if (path.equals(NAME)) {
      change(() -> document.setName(text));
    } else if (path.equals(DESCRIPTION)) {
      change(() -> document.setDescription(text));
    } else {
      throw new IllegalArgumentException("the row " + path + " is chosen, not typed");
    }
  }

  /**
   * A choice in a row of the page: a button pressed, a mission added, or one of the missions that
   * open a mission turned on or off.
   *
   * @param row the row
   * @param index the choice
   */
  void choose(PropertyRows.Row row, int index) {
    String path = row.shown().path();
    if (path.equals(NEW)) {
      if (m.mayDiscard(false, true)) {
        create();
      }
      return;
    }
    if (path.equals(SAVE)) {
      save();
      return;
    }
    if (path.equals(ADD)) {
      String mission = (String) row.values().get(index);
      if (!mission.isEmpty()) {
        change(() -> document.add(mission));
      }
      return;
    }
    Matcher entry = ENTRY.matcher(path);
    if (!entry.matches()) {
      throw new IllegalArgumentException("the row " + path + " is not chosen");
    }
    int at = Integer.parseInt(entry.group(1));
    switch (entry.group(2)) {
      case AFTER -> {
        String by = (String) row.values().get(index);
        boolean opens = !row.shown().chosen().get(index);
        change(() -> document.setOpenedBy(at, by, opens));
      }
      case UP -> change(() -> document.move(at, -1));
      case DOWN -> change(() -> document.move(at, 1));
      default -> change(() -> document.remove(at));
    }
  }

  /** Makes a change of the campaign; one the document refuses is told in the status line. */
  private void change(Runnable change) {
    try {
      change.run();
      m.campaignChanged();
    } catch (IllegalArgumentException e) {
      m.status = m.failed("editor.refused", e);
    }
  }
}
